package com.owca.logistics.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import com.owca.logistics.builder.ShipmentBuilder;
import com.owca.logistics.enums.ParcelSystemStatus;
import com.owca.logistics.enums.ShipmentStatus;
import com.owca.logistics.enums.ShipmentType; // Untuk mengambil info Kurir
import com.owca.logistics.enums.UserRole; // Jika diperlukan
import com.owca.logistics.exception.OperationNotAllowedException;
import com.owca.logistics.model.CustomsData;
import com.owca.logistics.model.InternationalShipment;
import com.owca.logistics.model.Parcel;
import com.owca.logistics.model.SearchCriteria;
import com.owca.logistics.model.Shipment;
import com.owca.logistics.model.User;
import com.owca.logistics.repository.IShipmentRepository;
import com.owca.logistics.repository.IUserRepository;

public class ShipmentService implements IShipmentService {

    private final IShipmentRepository shipmentRepository;
    private final IParcelService parcelService; // Dependensi ke ParcelService
    private final IUserRepository userRepository; // Untuk validasi kurir jika diperlukan
    private final IAuthenticationService authenticationService; // Untuk cek peran

    public ShipmentService(IShipmentRepository shipmentRepository,
                           IParcelService parcelService,
                           IUserRepository userRepository,
                           IAuthenticationService authenticationService) {
        this.shipmentRepository = shipmentRepository;
        this.parcelService = parcelService;
        this.userRepository = userRepository;
        this.authenticationService = authenticationService;
    }

    @Override
    public Shipment createNewShipment(String shipmentID, String destAddress, ShipmentType type,
                                      String senderName, String senderPhone, String receiverName, String receiverPhone,
                                      List<String> parcelIds, CustomsData customsData) {
        // ensureAdminPrivileges("membuat pengiriman baru"); // Sebaiknya diaktifkan

        if (shipmentID == null || shipmentID.trim().isEmpty()) {
            throw new IllegalArgumentException("Shipment ID tidak boleh kosong.");
        }
        if (shipmentRepository.existsById(shipmentID)) {
            throw new IllegalArgumentException("Shipment ID '" + shipmentID + "' sudah digunakan.");
        }
        if (destAddress == null || destAddress.trim().isEmpty()) {
            throw new IllegalArgumentException("Alamat tujuan tidak boleh kosong.");
        }
        if (type == null) {
            throw new IllegalArgumentException("Tipe pengiriman tidak boleh kosong.");
        }
        if (senderName == null || senderName.trim().length() < 3 || senderPhone == null || senderPhone.trim().length() < 10 || senderPhone.trim().length() > 15) {
            throw new IllegalArgumentException("Informasi pengirim tidak valid (nama min 3 char, telepon 10-15 digit).");
        }
        if (receiverName == null || receiverName.trim().length() < 3 || receiverPhone == null || receiverPhone.trim().length() < 10 || receiverPhone.trim().length() > 15) {
            throw new IllegalArgumentException("Informasi penerima tidak valid (nama min 3 char, telepon 10-15 digit).");
        }
        if (type == ShipmentType.INTERNATIONAL && customsData == null) {
            throw new IllegalArgumentException("Pengiriman Internasional memerlukan informasi bea cukai.");
        }

        // Untuk createNewShipment, assignedCourierId bisa null awalnya,
        // atau di-assign nanti saat status menjadi MENUNGGU_KURIR
        ShipmentBuilder builder = new ShipmentBuilder(shipmentID)
                .withDestinationAddress(destAddress)
                .withType(type)
                .withSender(senderName, senderPhone)
                .withReceiver(receiverName, receiverPhone);
                // .withAssignedCourierId(null); // Builder perlu metode ini

        if (type == ShipmentType.INTERNATIONAL) {
            builder.withCustomsData(customsData);
        }

        List<Parcel> resolvedParcels = new ArrayList<>();
        if (parcelIds != null && !parcelIds.isEmpty()) {
            for (String parcelId : parcelIds) {
                Optional<Parcel> parcelOpt = parcelService.getParcelById(parcelId);
                if (!parcelOpt.isPresent() || parcelOpt.get().getStatus() != ParcelSystemStatus.REGISTERED) {
                    throw new IllegalArgumentException("Parcel dengan ID '" + parcelId + "' tidak ditemukan atau statusnya bukan REGISTERED.");
                }
                resolvedParcels.add(parcelOpt.get());
            }
            // Builder.withParcels akan memanggil shipment.addParcel() yang mengupdate status parsel
        }

        Shipment newShipment = builder.build();
        // Set parsel setelah objek shipment utama (Domestic/International) dibuat oleh builder
        // agar metode addParcel di Shipment bisa dipanggil dengan benar
        if (!resolvedParcels.isEmpty()) {
            for(Parcel p : resolvedParcels) {
                newShipment.addParcel(p);
            }
        }
        
        // Konstruktor Shipment sudah mengatur status awal ke PENDING dan membuat log awal.
        return shipmentRepository.save(newShipment);
    }

    @Override
    public Optional<Shipment> getShipmentById(String shipmentId) {
        return shipmentRepository.findById(shipmentId);
    }

    @Override
    public List<Shipment> getAllShipments() {
        return shipmentRepository.findAll();
    }

    @Override
    public List<Shipment> getShipmentsByCourier(String courierId) {
        try {
            return shipmentRepository.findByCourierId(courierId);
        } catch (Exception e) {
            System.err.println("❌ Failed to get shipments for courier " + courierId + ": " + e.getMessage());
            return new ArrayList<>();
        }
    }
    
    @Override
    public Optional<Shipment> updateShipmentStatus(String shipmentId, ShipmentStatus newStatus) {
        try {
            Optional<Shipment> shipmentOpt = shipmentRepository.findById(shipmentId);
            if (shipmentOpt.isPresent()) {
                Shipment shipment = shipmentOpt.get();
                shipment.setStatus(newStatus);
                shipment.setUpdatedDate(LocalDateTime.now());
                
                shipmentRepository.update(shipment);
                
                System.out.println("✅ Updated shipment " + shipmentId + " status to " + newStatus);
                return Optional.of(shipment);
            }
            return Optional.empty();
        } catch (Exception e) {
            System.err.println("❌ Failed to update shipment status: " + e.getMessage());
            return Optional.empty();
        }
    }
    
    @Override
    public Optional<Shipment> unassignCourier(String shipmentId) {
        try {
            Optional<Shipment> shipmentOpt = shipmentRepository.findById(shipmentId);
            if (shipmentOpt.isPresent()) {
                Shipment shipment = shipmentOpt.get();
                shipment.setAssignedCourierId(null);
                shipment.setUpdatedDate(LocalDateTime.now());
                
                shipmentRepository.update(shipment);
                
                System.out.println("✅ Unassigned courier from shipment " + shipmentId);
                return Optional.of(shipment);
            }
            return Optional.empty();
        } catch (Exception e) {
            System.err.println("❌ Failed to unassign courier: " + e.getMessage());
            return Optional.empty();
        }
    }
    
    @Override
    public Optional<Shipment> reassignCourier(String shipmentId, String newCourierId) {
        try {
            Optional<Shipment> shipmentOpt = shipmentRepository.findById(shipmentId);
            if (shipmentOpt.isPresent()) {
                Shipment shipment = shipmentOpt.get();
                shipment.setAssignedCourierId(newCourierId);
                shipment.setStatus(ShipmentStatus.SHIPMENT_PROCESSING); // Reset to processing
                shipment.setUpdatedDate(LocalDateTime.now());
                
                shipmentRepository.update(shipment);
                
                System.out.println("✅ Reassigned shipment " + shipmentId + " to courier " + newCourierId);
                return Optional.of(shipment);
            }
            return Optional.empty();
        } catch (Exception e) {
            System.err.println("❌ Failed to reassign courier: " + e.getMessage());
            return Optional.empty();
        }
    }
    
    @Override
    public List<Shipment> getReassignableShipments() {
        try {
            return shipmentRepository.findAll().stream()
                .filter(shipment -> 
                    (shipment.getAssignedCourierId() == null || shipment.getAssignedCourierId().isEmpty()) &&
                    (shipment.getStatus() == ShipmentStatus.SHIPMENT_FAILED || 
                     shipment.getStatus() == ShipmentStatus.SHIPMENT_PENDING ||
                     shipment.getStatus() == ShipmentStatus.SHIPMENT_AWAITING_COURIER))
                .collect(Collectors.toList());
        } catch (Exception e) {
            System.err.println("❌ Failed to get reassignable shipments: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    @Override
    public Optional<Shipment> updateShipmentStatus(String shipmentId, ShipmentStatus newStatus, String message, String actorId) {
        if (shipmentId == null || newStatus == null) {
            throw new IllegalArgumentException("Shipment ID dan status baru tidak boleh null.");
        }

        Optional<Shipment> shipmentOpt = shipmentRepository.findById(shipmentId);
        if (!shipmentOpt.isPresent()) {
            return Optional.empty();
        }
        Shipment shipment = shipmentOpt.get();

        UserRole currentUserRole = authenticationService.getCurrentUserRole();
        User currentUser = authenticationService.getCurrentUser(); // actorId seharusnya adalah currentUser.getUserId()

        if (currentUser == null) {
            throw new OperationNotAllowedException("Tidak ada pengguna yang terautentikasi untuk melakukan operasi ini.");
        }
        // actorId dari parameter sekarang dibandingkan dengan ID pengguna yang sedang login
        // Ini lebih aman daripada menerima actorId sebagai parameter bebas.
        String authenticatedActorId = currentUser.getUserId();


        if (currentUserRole == UserRole.COURIER) {
            // Pastikan actorId yang melakukan aksi adalah kurir yang ter-assign ke shipment ini
            // atau jika statusnya adalah MENUNGGU_KURIR, kurir boleh mengambilnya.
            if (shipment.getStatus() == ShipmentStatus.SHIPMENT_AWAITING_COURIER && newStatus == ShipmentStatus.SHIPMENT_SHIPPED) {
                // Kurir "mengambil" tugas ini. Set assignedCourierId.
                // Pastikan actorId adalah ID dari currentUser yang merupakan Courier.
                if (!authenticatedActorId.equals(shipment.getAssignedCourierId()) && shipment.getAssignedCourierId() != null && !shipment.getAssignedCourierId().isEmpty()) {
                     throw new OperationNotAllowedException("Kurir " + authenticatedActorId + " tidak di-assign ke pengiriman " + shipmentId + " yang sudah dipegang kurir lain.");
                }
                shipment.setAssignedCourierId(authenticatedActorId); // Model Shipment perlu setter ini
            } else if (shipment.getStatus() == ShipmentStatus.SHIPMENT_SHIPPED &&
                       (newStatus == ShipmentStatus.SHIPMENT_ARRIVED || newStatus == ShipmentStatus.SHIPMENT_FAILED)) {
                // Kurir yang sudah di-assign yang boleh update
                if (shipment.getAssignedCourierId() == null || !shipment.getAssignedCourierId().equals(authenticatedActorId)) {
                    throw new OperationNotAllowedException("Hanya kurir yang di-assign ("+ shipment.getAssignedCourierId() +") yang dapat mengubah status pengiriman ini. Anda: " + authenticatedActorId);
                }
            } else {
                throw new OperationNotAllowedException("Kurir tidak diizinkan melakukan transisi status dari " + shipment.getStatus() + " ke " + newStatus + " untuk pengiriman ini.");
            }
        } else if (currentUserRole != UserRole.ADMIN) {
            throw new OperationNotAllowedException("Hanya Admin atau Kurir yang berhak yang dapat mengubah status pengiriman.");
        }
        
        // Jika status berubah menjadi SHIPMENT_AWAITING_COURIER oleh Admin, assignedCourierId bisa di-reset (opsional)
        if (currentUserRole == UserRole.ADMIN && newStatus == ShipmentStatus.SHIPMENT_AWAITING_COURIER) {
            shipment.setAssignedCourierId(null); // Atau ID kurir spesifik
        }


        shipment.updateStatus(newStatus, message != null ? message : newStatus.getDisplayName());
        return Optional.of(shipmentRepository.save(shipment));
    }


    @Override
    public Optional<Shipment> addParcelToShipment(String shipmentId, String parcelId) {
        ensureAdminPrivileges("menambah parsel ke pengiriman");
        Optional<Shipment> shipmentOpt = shipmentRepository.findById(shipmentId);
        if (!shipmentOpt.isPresent()) {
            return Optional.empty();
        }
        Shipment shipment = shipmentOpt.get();

        if (shipment.getStatus() != ShipmentStatus.SHIPMENT_PENDING && shipment.getStatus() != ShipmentStatus.SHIPMENT_PROCESSING) {
            throw new IllegalStateException("Tidak dapat menambah parsel. Status pengiriman saat ini: " + shipment.getStatus().getDisplayName());
        }

        Optional<Parcel> parcelOpt = parcelService.getParcelById(parcelId);
        if (!parcelOpt.isPresent() || parcelOpt.get().getStatus() != ParcelSystemStatus.REGISTERED) {
            throw new IllegalArgumentException("Parcel dengan ID '" + parcelId + "' tidak ditemukan atau statusnya bukan REGISTERED.");
        }

        shipment.addParcel(parcelOpt.get());
        return Optional.of(shipmentRepository.save(shipment));
    }

    @Override
    public Optional<Shipment> removeParcelFromShipment(String shipmentId, String parcelId) {
        ensureAdminPrivileges("menghapus parsel dari pengiriman");
        Optional<Shipment> shipmentOpt = shipmentRepository.findById(shipmentId);
        if (!shipmentOpt.isPresent()) {
            return Optional.empty();
        }
        Shipment shipment = shipmentOpt.get();

        if (shipment.getStatus() != ShipmentStatus.SHIPMENT_PENDING && shipment.getStatus() != ShipmentStatus.SHIPMENT_PROCESSING) {
            throw new IllegalStateException("Tidak dapat menghapus parsel. Status pengiriman saat ini: " + shipment.getStatus().getDisplayName());
        }

        Optional<Parcel> parcelToRemoveOpt = shipment.getItemList().stream()
                .filter(p -> p.getID().equals(parcelId))
                .findFirst();

        if (parcelToRemoveOpt.isPresent()) {
            shipment.removeParcel(parcelToRemoveOpt.get());
            parcelService.updateParcelStatus(parcelId, ParcelSystemStatus.REGISTERED);
            return Optional.of(shipmentRepository.save(shipment));
        }
        throw new IllegalArgumentException("Parcel dengan ID '" + parcelId + "' tidak ditemukan dalam pengiriman ini.");
    }

    @Override
    public List<Shipment> searchShipments(SearchCriteria criteria) {
        List<Shipment> allShipments = shipmentRepository.findAll();
        if (criteria == null) {
            return allShipments;
        }

        return allShipments.stream()
                .filter(s -> !criteria.hasKeyword() ||
                             (s.getShipmentID().toLowerCase().contains(criteria.getKeyword().toLowerCase()) ||
                              s.getDestAddress().toLowerCase().contains(criteria.getKeyword().toLowerCase())
                             ))
                .filter(s -> !criteria.hasTypeFilter() || s.getType() == criteria.getType())
                .filter(s -> !criteria.hasStatusFilter() || s.getStatus() == criteria.getStatus())
                .collect(Collectors.toList());
    }

    @Override
    public List<Shipment> getShipmentsForCourierDashboard(String courierId) {
        // Sekarang menggunakan assignedCourierId dari model Shipment
        if (courierId == null || courierId.trim().isEmpty()) {
            throw new IllegalArgumentException("Courier ID tidak boleh kosong.");
        }
        // Idealnya, ini menjadi query di IShipmentRepository untuk efisiensi:
        // return shipmentRepository.findByAssignedCourierIdAndStatus(courierId, ShipmentStatus.SHIPMENT_AWAITING_COURIER);
        // Untuk saat ini, filter di service layer:
        return shipmentRepository.findAll().stream()
                .filter(s -> s.getStatus() == ShipmentStatus.SHIPMENT_AWAITING_COURIER &&
                             courierId.equals(s.getAssignedCourierId()))
                .collect(Collectors.toList());
    }

    @Override
    public Optional<Shipment> editShipmentDetails(String shipmentId, String destAddress, String senderName, String senderPhone, String receiverName, String receiverPhone, CustomsData customsData) {
        ensureAdminPrivileges("mengedit detail pengiriman");
        Optional<Shipment> shipmentOpt = shipmentRepository.findById(shipmentId);
        if (!shipmentOpt.isPresent()) {
            return Optional.empty();
        }
        Shipment shipment = shipmentOpt.get();

        if (shipment.getStatus() != ShipmentStatus.SHIPMENT_PENDING && shipment.getStatus() != ShipmentStatus.SHIPMENT_PROCESSING) {
            throw new IllegalStateException("Detail pengiriman tidak dapat diubah. Status saat ini: " + shipment.getStatus().getDisplayName());
        }

        boolean changed = false;
        if (destAddress != null && !destAddress.trim().isEmpty()) {
            shipment.setDestAddress(destAddress); changed = true;
        }
        if (senderName != null && !senderName.trim().isEmpty() && senderName.trim().length() >= 3) {
            shipment.setSender(senderName); changed = true;
        }
        if (senderPhone != null && !senderPhone.trim().isEmpty() && senderPhone.trim().length() >= 10 && senderPhone.trim().length() <= 15) {
            shipment.setSenderTelephone(senderPhone); changed = true;
        }
        if (receiverName != null && !receiverName.trim().isEmpty() && receiverName.trim().length() >= 3) {
            shipment.setReceiver(receiverName); changed = true;
        }
        if (receiverPhone != null && !receiverPhone.trim().isEmpty() && receiverPhone.trim().length() >= 10 && receiverPhone.trim().length() <= 15) {
            shipment.setReceiverTelephone(receiverPhone); changed = true;
        }

        if (shipment instanceof InternationalShipment && customsData != null) {
            InternationalShipment internationalShip = (InternationalShipment) shipment;
            internationalShip.setCustomsData(customsData);
            changed = true;
        }


        if (changed) {
            // Menggunakan status saat ini karena hanya detail yang berubah, bukan status alur kerja
            shipment.updateStatus(shipment.getStatus(), "Detail pengiriman diperbarui.");
            return Optional.of(shipmentRepository.save(shipment));
        }
        return Optional.of(shipment);
    }

    @Override
    public boolean deleteShipment(String shipmentId) {
        ensureAdminPrivileges("menghapus pengiriman");
        Optional<Shipment> shipmentOpt = getShipmentById(shipmentId);
        if (shipmentOpt.isPresent()) {
            Shipment shipment = shipmentOpt.get();
            if (shipment.getStatus() == ShipmentStatus.SHIPMENT_PENDING) {
                for (Parcel p : shipment.getItemList()) {
                    parcelService.updateParcelStatus(p.getID(), ParcelSystemStatus.REGISTERED);
                }
                shipmentRepository.deleteById(shipmentId);
                return true;
            } else {
                throw new IllegalStateException("Pengiriman tidak dapat dihapus. Status saat ini: " + shipment.getStatus().getDisplayName());
            }
        }
        return false;
    }

    // Metode helper untuk memastikan pengguna saat ini adalah Admin.
    private void ensureAdminPrivileges(String actionDescription) {
        if (!authenticationService.isAuthenticated() ||
            authenticationService.getCurrentUserRole() != UserRole.ADMIN) {
            throw new OperationNotAllowedException("Hanya Admin yang dapat " + actionDescription + ".");
        }
    }
}
