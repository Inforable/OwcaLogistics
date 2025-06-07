package com.owca.helloworld;

import com.owca.logistics.plugin.IAdminDashboardPlugin;
import com.owca.logistics.plugin.PluginDescriptor;
import com.owca.logistics.service.ServiceFacade;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public class HelloWorldPlugin implements IAdminDashboardPlugin {
    private PluginDescriptor descriptor;
    private ServiceFacade serviceFacade;

    @Override
    public void initialize(ServiceFacade serviceFacade) {
        descriptor = new PluginDescriptor(
            "hello-world",
            "Hello World Plugin",
            "1.0.0",
            "Plugin demo sederhana untuk menampilkan Hello World di dashboard admin.",
            "OWCA Team"
        );
        this.serviceFacade = serviceFacade;
    }

    @Override
    public void start() {
        // Tidak perlu aksi khusus
    }

    @Override
    public void stop() {
        // Tidak perlu aksi khusus
    }

    @Override
    public PluginDescriptor getDescriptor() {
        return descriptor;
    }

    @Override
    public Node getAdminDashboardUI() {
        VBox root = new VBox(12);
        root.setStyle("-fx-padding: 24; -fx-background-color: #f9f9f9;");
        Label title = new Label("Hello World Plugin");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        Label content = new Label("Halo, ini adalah plugin Hello World! 🎉");
        root.getChildren().addAll(title, content);
        return root;
    }
}