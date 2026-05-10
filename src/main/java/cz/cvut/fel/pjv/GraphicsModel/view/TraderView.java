package cz.cvut.fel.pjv.GraphicsModel.view;

import cz.cvut.fel.pjv.GraphicsModel.ImgId;
import cz.cvut.fel.pjv.impl.items.Item;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.Map;

public class TraderView extends VBox {
    private static final int ICON_SIZE = 48;
    private static final int SHOP_COLUMNS = 3;

    private final GridPane shopGrid;
    private final Map<ImgId, Image> images;
    private final Label itemInfo;
    private final java.util.function.IntConsumer onBuy;
    private final Label messageLabel;

    public TraderView(Runnable onClose, Map<ImgId, Image> images, java.util.function.IntConsumer onBuy) {
        this.onBuy = onBuy;
        this.images = images;

        setSpacing(20);
        setAlignment(Pos.CENTER);
        setStyle("-fx-background-color: rgba(0, 0, 0, 0.85);");

        Label title = new Label("TRADER");
        title.setStyle(
                "-fx-text-fill: #ff2fd6;" +
                        "-fx-font-size: 44px;" +
                        "-fx-font-weight: bold;"
        );

        shopGrid = new GridPane();
        shopGrid.setHgap(20);
        shopGrid.setVgap(20);
        shopGrid.setAlignment(Pos.CENTER);

        itemInfo = new Label("Hover an item");
        itemInfo.setPrefWidth(360);
        itemInfo.setMinWidth(360);
        itemInfo.setMaxWidth(360);

        itemInfo.setPrefHeight(170);
        itemInfo.setMinHeight(170);
        itemInfo.setMaxHeight(170);

        itemInfo.setWrapText(true);
        itemInfo.setAlignment(Pos.TOP_LEFT);

        itemInfo.setStyle(
                "-fx-text-fill: white;" +
                        "-fx-font-size: 16px;" +
                        "-fx-background-color: rgba(10, 10, 30, 0.85);" +
                        "-fx-border-color: #ff2fd6;" +
                        "-fx-border-width: 2px;" +
                        "-fx-padding: 15px;"
        );

        Button closeButton = createButton("Close");
        closeButton.setOnAction(e -> onClose.run());

        messageLabel = new Label("");
        messageLabel.setStyle("-fx-text-fill: red;");

        HBox content = new HBox(40);
        content.setAlignment(Pos.CENTER);
        content.getChildren().addAll(shopGrid, itemInfo);

        getChildren().addAll(title, content, messageLabel, closeButton);
    }

    public void update(List<Item> itemsForSale) {
        messageLabel.setText("");
        shopGrid.getChildren().clear();

        if (itemsForSale.isEmpty()) {
            Label emptyText = new Label("No items for sale");
            emptyText.setStyle("-fx-text-fill: white; -fx-font-size: 18px;");
            shopGrid.add(emptyText, 0, 0);
            return;
        }

        int col = 0;
        int row = 0;

        for (int i = 0; i < itemsForSale.size(); i++) {
            Item item = itemsForSale.get(i);
            VBox slot = createShopSlot(item, i);

            shopGrid.add(slot, col, row);

            col++;
            if (col == SHOP_COLUMNS) {
                col = 0;
                row++;
            }
        }
    }

    private VBox createShopSlot(Item item, int index) {
        VBox slot = new VBox(8);
        slot.setAlignment(Pos.CENTER);
        slot.setPrefSize(150, 160);
        slot.setStyle(getNormalSlotStyle());

        Image image = images.get(item.getType().getIcon());

        if (image != null) {
            ImageView icon = new ImageView(image);
            icon.setFitWidth(ICON_SIZE);
            icon.setFitHeight(ICON_SIZE);
            slot.getChildren().add(icon);
        }

        Label name = new Label(item.getType().getDisplayName());
        name.setStyle("-fx-text-fill: white; -fx-font-size: 12px;");
        name.setWrapText(true);
        name.setMaxWidth(110);
        name.setAlignment(Pos.CENTER);

        Label price = new Label("Price: " + item.getPrice());
        price.setStyle("-fx-text-fill: #ffd700; -fx-font-size: 12px;");

        Button buyButton = createButton("Buy");

        buyButton.setOnAction(e -> {
            System.out.println("Buy button clicked: " + index);
            onBuy.accept(index);
        });

        slot.setOnMouseEntered(e -> {
            slot.setStyle(getHoverSlotStyle());
            itemInfo.setText(
                    item.getType().getDisplayName() + "\n\n" +
                            item.getType().getDescription()
            );
        });

        slot.setOnMouseExited(e -> {
            slot.setStyle(getNormalSlotStyle());
            itemInfo.setText("Hover an item");
        });

        slot.getChildren().addAll(name, price, buyButton);
        return slot;
    }

    private Button createButton(String text) {
        Button button = new Button(text);
        button.setPrefWidth(100);
        button.setPrefHeight(32);

        String normalStyle =
                "-fx-background-color: #111122;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 14px;" +
                        "-fx-border-color: #00f5ff;" +
                        "-fx-border-width: 2px;";

        String hoverStyle =
                "-fx-background-color: #00f5ff;" +
                        "-fx-text-fill: black;" +
                        "-fx-font-size: 14px;" +
                        "-fx-border-color: #00f5ff;" +
                        "-fx-border-width: 2px;";

        String pressedStyle =
                "-fx-background-color: #ff2fd6;" +
                        "-fx-text-fill: black;" +
                        "-fx-font-size: 14px;" +
                        "-fx-border-color: #ff2fd6;" +
                        "-fx-border-width: 2px;";

        button.setStyle(normalStyle);

        button.setOnMouseEntered(e -> button.setStyle(hoverStyle));
        button.setOnMouseExited(e -> button.setStyle(normalStyle));
        button.setOnMousePressed(e -> button.setStyle(pressedStyle));
        button.setOnMouseReleased(e -> button.setStyle(hoverStyle));

        return button;
    }

    private String getNormalSlotStyle() {
        return "-fx-border-color: #00f5ff;" +
                "-fx-border-width: 2px;" +
                "-fx-padding: 10px;" +
                "-fx-background-color: rgba(10, 10, 30, 0.85);";
    }

    private String getHoverSlotStyle() {
        return "-fx-border-color: #ff2fd6;" +
                "-fx-border-width: 2px;" +
                "-fx-padding: 10px;" +
                "-fx-background-color: rgba(20, 20, 60, 0.95);";
    }

    public void showMessage(String message) {
        itemInfo.setText(message);
    }
}
