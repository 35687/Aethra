import android.graphics.*;
import android.media.ImageReader;
import android.media.Image;
import android.hardware.HardwareBuffer;
import java.nio.file.Files;
import java.nio.file.Path;

/** Runs the production AGSL in Android, without a window or screen capture. */
public class AtmoPreviewCheck {
    private static Bitmap render(RuntimeShader shader) {
        RenderNode node = new RenderNode("Atmo depth regression test");
        node.setPosition(0, 0, 128, 128);
        RecordingCanvas canvas = node.beginRecording(128, 128);
        Paint paint = new Paint();
        paint.setShader(shader);
        canvas.drawRect(0, 0, 128, 128, paint);
        node.endRecording();
        ImageReader reader = ImageReader.newInstance(128, 128, PixelFormat.RGBA_8888, 2,
            HardwareBuffer.USAGE_GPU_SAMPLED_IMAGE | HardwareBuffer.USAGE_GPU_COLOR_OUTPUT);
        HardwareRenderer renderer = new HardwareRenderer();
        renderer.setSurface(reader.getSurface());
        renderer.setContentRoot(node);
        renderer.createRenderRequest().setWaitForPresent(true).syncAndDraw();
        Image image = reader.acquireNextImage();
        if (image == null) throw new AssertionError("No offscreen image");
        HardwareBuffer buffer = image.getHardwareBuffer();
        Bitmap hardware = Bitmap.wrapHardwareBuffer(buffer, ColorSpace.get(ColorSpace.Named.SRGB));
        if (hardware == null) throw new AssertionError("No offscreen render result");
        Bitmap result = hardware.copy(Bitmap.Config.ARGB_8888, false);
        hardware.recycle();
        buffer.close();
        image.close();
        renderer.destroy();
        reader.close();
        node.discardDisplayList();
        return result;
    }
    private static boolean close(int a, int b) {
        return Math.abs(Color.red(a)-Color.red(b)) <= 1
            && Math.abs(Color.green(a)-Color.green(b)) <= 1
            && Math.abs(Color.blue(a)-Color.blue(b)) <= 1;
    }
    public static void main(String[] args) {
        try {
            RuntimeShader shader = new RuntimeShader(Files.readString(Path.of(args[0])));
            shader.setFloatUniform("boxOrigin", 0f, 0f);
            shader.setFloatUniform("boxSize", 128f, 128f);
            shader.setFloatUniform("refraction", 3f, 6f);
            shader.setFloatUniform("refractionClassic", 11f, 22f);
            shader.setFloatUniform("magnification", 6f, 12f);
            shader.setFloatUniform("blurMin", 1f, 1f);
            shader.setFloatUniform("blurMax", 10f, 10f);
            shader.setFloatUniform("blurClassic", 1f, 1f);
            shader.setFloatUniform("mode", 1.08f);
            shader.setFloatUniform("opacity", 1f);
            shader.setFloatUniform("depthEnabled", 0f);
            shader.setFloatUniform("maskUsesAlpha", 0f);
            Bitmap photo = Bitmap.createBitmap(128,128,Bitmap.Config.ARGB_8888);
            Bitmap face = Bitmap.createBitmap(128,128,Bitmap.Config.ARGB_8888);
            Bitmap mask = Bitmap.createBitmap(128,128,Bitmap.Config.ARGB_8888);
            face.eraseColor(Color.WHITE);
            for(int y=0;y<128;y++) for(int x=0;x<128;x++) {
                photo.setPixel(x,y,Color.rgb(x*2,y*2,100));
                mask.setPixel(x,y,x<64 ? Color.WHITE : Color.BLACK);
            }
            shader.setInputShader("wallpaper",new BitmapShader(photo,Shader.TileMode.CLAMP,Shader.TileMode.CLAMP));
            shader.setInputShader("face",new BitmapShader(face,Shader.TileMode.CLAMP,Shader.TileMode.CLAMP));
            shader.setInputShader("subjectMask",new BitmapShader(mask,Shader.TileMode.CLAMP,Shader.TileMode.CLAMP));
            Bitmap off = render(shader);
            shader.setFloatUniform("depthEnabled",1f);
            Bitmap on = render(shader);
            if(!close(on.getPixel(30,64),photo.getPixel(30,64)))
                throw new AssertionError("Subject did not restore the original photo over the clock");
            if(close(off.getPixel(30,64),photo.getPixel(30,64)))
                throw new AssertionError("Fixture did not draw a visible clock to occlude");
            if(!close(on.getPixel(100,64),off.getPixel(100,64)))
                throw new AssertionError("Depth changed pixels outside the subject");
            System.out.println("PASS: AGSL depth hides clock under subject; uncovered clock is unchanged.");
        } catch(Throwable failure) {
            System.err.println("FAIL: "+failure);
            System.exit(1);
        }
    }
}
