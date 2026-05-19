package cz.cvut.fel.pjv.GraphicsModel.view;

import cz.cvut.fel.pjv.GraphicsModel.Graphics.ImgId;
import cz.cvut.fel.pjv.impl.items.Item;
import cz.cvut.fel.pjv.impl.unit.GameUnit;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.Map;

/**
 * Overlay view that displays the player's inventory.
 * <p>
 * Items are shown as icons in a grid. When the player hovers over an item,
 * the view displays its name, usage type and description.
 */
public class InventoryView extends VBox {
    private static final int ICON_SIZE = 48;
    private static final int COLUMNS = 5;

    private final GridPane itemGrid;
    private final Map<ImgId, Image> images;
    private final Label itemInfo;

    /**
     * Creates an inventory overlay.
     *
     * @param images loaded game images used for item icons
     */
    public InventoryView(Map<ImgId, Image> images) {
        this.images = images;

        setSpacing(25);
        setAlignment(Pos.CENTER);
        setStyle("-fx-background-color: rgba(0, 0, 0, 0.80);");

        Label title = new Label("INVENTORY");
        title.setStyle(
                "-fx-text-fill: #00f5ff;" +
                        "-fx-font-size: 44px;" +
                        "-fx-font-weight: bold;"
        );

        itemGrid = new GridPane();
        itemGrid.setHgap(15);
        itemGrid.setVgap(15);
        itemGrid.setAlignment(Pos.CENTER);

        itemInfo = new Label("Hover an item");
        itemInfo.setPrefWidth(280);
        itemInfo.setWrapText(true);
        itemInfo.setStyle(
                "-fx-text-fill: white;" +
                        "-fx-font-size: 16px;" +
                        "-fx-background-color: rgba(0, 0, 0, 0.55);" +
                        "-fx-border-color: #00f5ff;" +
                        "-fx-border-width: 2px;" +
                        "-fx-padding: 15px;"
        );

        HBox content = new HBox(40);
        content.setAlignment(Pos.CENTER);
        content.getChildren().addAll(itemGrid, itemInfo);

        getChildren().addAll(title, content);
    }

    /**
     * Updates the inventory grid using items from the given unit.
     *
     * @param unit unit whose inventory should be displayed
     */
    public void update(GameUnit unit) {
        itemGrid.getChildren().clear();

        var items = unit.getInventory().getItems();

        if (items.isEmpty()) {
            Label emptyText = new Label("No items yet");
            emptyText.setStyle("-fx-text-fill: white; -fx-font-size: 18px;");
            itemGrid.add(emptyText, 0, 0);
            return;
        }

        int col = 0;
        int row = 0;

        for (Item item : items) {
            VBox slot = createItemSlot(item);
            itemGrid.add(slot, col, row);

            col++;
            if (col == COLUMNS) {
                col = 0;
                row++;
            }
        }
    }

    private VBox createItemSlot(Item item) {
        VBox slot = new VBox(6);
        slot.setAlignment(Pos.CENTER);
        slot.setPrefSize(100, 90);
        slot.setStyle(getNormalSlotStyle());

        Image image = images.get(item.getType().getIcon());

        if (image != null) {
            ImageView icon = new ImageView(image);
            icon.setFitWidth(ICON_SIZE);
            icon.setFitHeight(ICON_SIZE);
            slot.getChildren().add(icon);
        }

        Label name = new Label(item.getType().getDisplayName());
        name.setStyle("-fx-text-fill: white; -fx-font-size: 11px;");
        slot.getChildren().add(name);

        Tooltip.install(slot, new Tooltip(item.getType().getDisplayName()));

        slot.setOnMouseEntered(e -> {
            slot.setStyle(getHoverSlotStyle());
            itemInfo.setText(getItemInfoText(item));
        });

        slot.setOnMouseExited(e -> {
            slot.setStyle(getNormalSlotStyle());
            itemInfo.setText("Hover an item");
        });

        return slot;
    }

    private String getItemInfoText(Item item) {
        return item.getType().getDisplayName() + "\n\n" +
                "Type: " + formatUsageType(item) + "\n\n" +
                item.getType().getDescription();
    }

    private String formatUsageType(Item item) {
        return switch (item.getType().getUsageType()) {
            case PASSIVE -> "Passive";
            case ACTIVE -> "Active";
            case AUTOMATIC -> "Automatic";
        };
    }

    private String getNormalSlotStyle() {
        return "-fx-border-color: #00f5ff;" +
                "-fx-border-width: 2px;" +
                "-fx-background-color: rgba(10, 10, 30, 0.85);" +
                "-fx-padding: 8px;";
    }

    private String getHoverSlotStyle() {
        return "-fx-border-color: #ff2fd6;" +
                "-fx-border-width: 2px;" +
                "-fx-background-color: rgba(20, 20, 60, 0.95);" +
                "-fx-padding: 8px;";
    }
}
