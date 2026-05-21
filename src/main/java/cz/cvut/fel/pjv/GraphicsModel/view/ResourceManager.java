package cz.cvut.fel.pjv.GraphicsModel.view;

import cz.cvut.fel.pjv.GraphicsModel.Graphics.ImgId;
import javafx.scene.image.Image;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

/**
 * Manages game image resources.
 * <p>
 * This class is responsible for loading images from resources and providing
 * access to them via {@link ImgId}.
 */
public class ResourceManager {
    private static final Logger logger = LoggerFactory.getLogger(ResourceManager.class);

    private final Map<ImgId, Image> images = new HashMap<>();

    /**
     * Loads all images defined in {@link ImgId}.
     */
    public void loadImages() {
        for (ImgId imgId : ImgId.values()) {
            String path = "/" + imgId.getImageName();

            if (getClass().getResource(path) == null) {
                logger.warn("Image not found: {}", path);
                continue;
            }

            Image image = new Image(getClass().getResource(path).toExternalForm());
            images.put(imgId, image);
            imgId.setWidth(image.getWidth());
            imgId.setHeight(image.getHeight());
        }
    }

    /**
     * Gets an image by its ID.
     *
     * @param imgId image ID
     * @return JavaFX image, or {@code null} if not found
     */
    public Image getImage(ImgId imgId) {
        return images.get(imgId);
    }

    /**
     * Returns a map of all loaded images.
     *
     * @return map of images
     */
    public Map<ImgId, Image> getImages() {
        return images;
    }
}
