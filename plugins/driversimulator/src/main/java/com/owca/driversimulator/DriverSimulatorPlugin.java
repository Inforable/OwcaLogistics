package com.owca.driversimulator;

import com.owca.logistics.plugin.IAdminDashboardPlugin;
import com.owca.logistics.plugin.PluginDescriptor;
import com.owca.logistics.service.ServiceFacade;
import com.owca.logistics.model.Shipment;
import com.owca.logistics.model.Courier;
import com.owca.logistics.enums.ShipmentStatus;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.Random;

public class DriverSimulatorPlugin implements IAdminDashboardPlugin {
    private PluginDescriptor descriptor;
    private ServiceFacade serviceFacade;

    @Override
    public void initialize(ServiceFacade serviceFacade) {
        this.serviceFacade = serviceFacade;
        descriptor = new PluginDescriptor(
            "driver-simulator",
            "Driver Simulator Plugin",
            "1.0.0",
            "Simulasi otomatis pengiriman oleh kurir.",
            "OWCA Team"
        );
    }

    @Override
    public void start() {}

    @Override
    public void stop() {}

    @Override
    public PluginDescriptor getDescriptor() {
        return descriptor;
    }

    @Override
    public Node getAdminDashboardUI() {
        VBox root = new VBox(10);
        Label info = new Label("Simulasi otomatis pengiriman oleh kurir.");
        Button btn = new Button("Simulasikan Pengiriman");
        btn.setOnAction(e -> runSimulationAsync());
        root.getChildren().addAll(info, btn);
        return root;
    }

    private void runSimulationAsync() {
        new Thread(this::runSimulation).start();
    }

    private void runSimulation() {
        List<Shipment> shipments = serviceFacade.getShipmentService().getAllShipments();
        List<Courier> couriers = serviceFacade.getCourierService().getAllActiveCouriers();
        if (couriers.isEmpty()) {
            System.out.println("Tidak ada kurir aktif.");
            return;
        }

        Random rand = new Random();
        for (Shipment shipment : shipments) {
            // Hanya proses shipment yang statusnya SHIPMENT_PENDING dan belum ada kurir
            // Assign courier dan ubah status ke SHIPPED hanya jika shipment masih PENDING dan belum ada kurir
            if (shipment.getStatus() == ShipmentStatus.SHIPMENT_PENDING && shipment.getAssignedCourierId() == null) {
                Courier courier = couriers.get(rand.nextInt(couriers.size()));
                // Assign courier dan ubah status ke SHIPPED
                serviceFacade.getShipmentService().updateShipment(
                    shipment.getShipmentID(),
                    shipment.getNoResi(),
                    shipment.getDestAddress(),
                    shipment.getType(),
                    shipment.getSender(),
                    shipment.getSenderTelephone(),
                    shipment.getReceiver(),
                    shipment.getReceiverTelephone(),
                    null, // parcelIds tidak diubah
                    null, // customsData tidak diubah
                    courier.getUserId()
                );
                // Ubah status ke SHIPPED (oleh kurir)
                serviceFacade.getShipmentService().updateShipmentStatus(
                    shipment.getShipmentID(),
                    ShipmentStatus.SHIPMENT_SHIPPED,
                    "Simulasi: pengiriman diambil kurir",
                    null
                );
                // Delay simulasi
                try { Thread.sleep(1000 + rand.nextInt(2000)); } catch (InterruptedException ignored) {}
                // Ubah status ke ARRIVED
                serviceFacade.getShipmentService().updateShipmentStatus(
                    shipment.getShipmentID(),
                    ShipmentStatus.SHIPMENT_ARRIVED,
                    "Simulasi pengiriman selesai",
                    null
                );
            }
        }
        System.out.println("Simulasi pengiriman selesai.");
    }
}