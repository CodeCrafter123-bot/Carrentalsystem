package Utils;

import org.opencv.core.Core;
import org.opencv.core.Mat;
import org.opencv.videoio.VideoCapture;
import org.opencv.imgcodecs.Imgcodecs;

import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Camera {

    static {
        System.loadLibrary(Core.NATIVE_LIBRARY_NAME);
    }

    public static String takePhoto(int userID, String reason) {

        // ====== Base Folder Inside Your Project ======
        String basePath = System.getProperty("user.dir") + "/ImagesTaken/";
        String reasonFolder = basePath + reason + "/";

        File folder = new File(reasonFolder);
        if (!folder.exists()) folder.mkdirs(); // auto-create folder

        // ====== File Name ======
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String fileName = reason + "_User" + userID + "_" + timestamp + ".png";

        String fullPath = reasonFolder + fileName;

        // ====== Capture Camera Image ======
        VideoCapture camera = new VideoCapture(0);

        if (!camera.isOpened()) {
            System.out.println("❌ Could not open camera.");
            return null;
        }

        Mat frame = new Mat();
        camera.read(frame);
        camera.release();

        Imgcodecs.imwrite(fullPath, frame);

        System.out.println("📸 Saved photo: " + fullPath);

        return fullPath;
    }
}
