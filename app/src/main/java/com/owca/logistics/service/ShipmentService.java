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
    public Shipment createNewShipment(String shipmentID, String noResi, String destAddress, ShipmentType type,
    String senderName, String senderPhone, String receiverName, String receiverPhone,
    List<String> parcelIds, CustomsData customsData) {
        // ensureAdminPrivileges("membuat pengiriman baru"); // Sebaiknya diaktifkan
    
        // ✅ DEBUG: Log incoming parameters
        System.out.println("🔍 createNewShipment called with:");
        System.out.println("  - shipmentID: " + shipmentID);
        System.out.println("  - parcelIds: " + (parcelIds != null ? parcelIds : "null"));
        System.out.println("  - parcelIds size: " + (parcelIds != null ? parcelIds.size() : "N/A"));
    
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
                .withNoResi(noResi)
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
            // ✅ DEBUG: Log parcel processing start
            System.out.println("🔍 Processing " + parcelIds.size() + " parcel IDs: " + parcelIds);
            
            for (String parcelId : parcelIds) {
                // ✅ DEBUG: Log each parcel processing
                System.out.println("🔍 Processing parcel ID: " + parcelId);
                
                Optional<Parcel> parcelOpt = parcelService.getParcelById(parcelId);
                
                if (!parcelOpt.isPresent()) {
                    // ✅ DEBUG: Log parcel not found
                    System.out.println("❌ Parcel not found: " + parcelId);
                    throw new IllegalArgumentException("Parcel dengan ID '" + parcelId + "' tidak ditemukan atau statusnya bukan REGISTERED.");
                }
                
                Parcel parcel = parcelOpt.get();
                // ✅ DEBUG: Log parcel found
                System.out.println("✅ Found parcel: " + parcel.getID() + " with status: " + parcel.getStatus());
                
                if (parcel.getStatus() != ParcelSystemStatus.REGISTERED) {
                    // ✅ DEBUG: Log wrong status
                    System.out.println("❌ Parcel has wrong status: " + parcel.getStatus() + " (expected REGISTERED)");
                    throw new IllegalArgumentException("Parcel dengan ID '" + parcelId + "' tidak ditemukan atau statusnya bukan REGISTERED.");
                }
                
                resolvedParcels.add(parcel);
                // ✅ DEBUG: Log parcel added
                System.out.println("✅ Added parcel to resolved list: " + parcel.getID());
            }
            // Builder.withParcels akan memanggil shipment.addParcel() yang mengupdate status parsel
        } else {
            // ✅ DEBUG: Log no parcels
            System.out.println("⚠️ No parcel IDs provided to service (parcelIds is null or empty)");
        }
    
        // ✅ DEBUG: Log resolved parcels
        System.out.println("🔍 Total resolved parcels: " + resolvedParcels.size());
    
        Shipment newShipment = builder.build();
        
        // Set parsel setelah objek shipment utama (Domestic/International) dibuat oleh builder
        // agar metode addParcel di Shipment bisa dipanggil dengan benar
        if (!resolvedParcels.isEmpty()) {
            // ✅ DEBUG: Log adding parcels to shipment
            System.out.println("🔍 Adding " + resolvedParcels.size() + " parcels to shipment");
            
            for(Parcel p : resolvedParcels) {
                // ✅ DEBUG: Log each parcel addition
                System.out.println("🔍 Adding parcel: " + p.getID() + " (current status: " + p.getStatus() + ")");
                newShipment.addParcel(p);
                // ✅ DEBUG: Log parcel status after addition
                System.out.println("✅ Parcel added, new status: " + p.getStatus());
            }
            
            // ✅ DEBUG: Log final parcel count
            System.out.println("✅ All parcels added to shipment");
        } else {
            // ✅ DEBUG: Log no parcels to add
            System.out.println("⚠️ No resolved parcels to add to shipment");
        }
    
        // ✅ DEBUG: Log final shipment state before save
        System.out.println("🔍 Final shipment parcel count before save: " + newShipment.getItemList().size());
        if (newShipment.getItemList().size() > 0) {
            System.out.println("🔍 Parcels in shipment before save:");
            for (Parcel p : newShipment.getItemList()) {
                System.out.println("  - " + p.getID() + " (" + p.getStatus() + ")");
            }
        }
        
        // Konstruktor Shipment sudah mengatur status awal ke PENDING dan membuat log awal.
        Shipment savedShipment = shipmentRepository.save(newShipment);
        
        // ✅ DEBUG: Log final saved shipment state
        System.out.println("🔍 Saved shipment parcel count: " + savedShipment.getItemList().size());
        
        return savedShipment;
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
    public Optional<Shipment> updateShipment(String shipmentId, String noResi, String destAddress, ShipmentType type,
                                            String senderName, String senderPhone, String receiverName, String receiverPhone,
                                            List<String> parcelIds, CustomsData customsData) {
        ensureAdminPrivileges("mengupdate pengiriman");
        
        System.out.println("🔍 updateShipment called for: " + shipmentId);
        System.out.println("  - parcelIds: " + (parcelIds != null ? parcelIds : "null"));
        System.out.println("  - parcelIds size: " + (parcelIds != null ? parcelIds.size() : "N/A"));
        
        Optional<Shipment> shipmentOpt = shipmentRepository.findById(shipmentId);
        if (!shipmentOpt.isPresent()) {
            return Optional.empty();
        }
        
        Shipment shipment = shipmentOpt.get();
        
        if (shipment.getStatus() != ShipmentStatus.SHIPMENT_PENDING && shipment.getStatus() != ShipmentStatus.SHIPMENT_PROCESSING) {
            throw new IllegalStateException("Detail pengiriman tidak dapat diubah. Status saat ini: " + shipment.getStatus().getDisplayName());
        }
        
        boolean changed = false;
        
        // ✅ Update basic fields
        if (noResi != null && !noResi.trim().isEmpty()) {
            shipment.setNoResi(noResi);
            changed = true;
        }
        
        if (destAddress != null && !destAddress.trim().isEmpty()) {
            shipment.setDestAddress(destAddress);
            changed = true;
        }
        
        if (senderName != null && !senderName.trim().isEmpty() && senderName.trim().length() >= 3) {
            shipment.setSender(senderName);
            changed = true;
        }
        
        if (senderPhone != null && !senderPhone.trim().isEmpty() && senderPhone.trim().length() >= 10 && senderPhone.trim().length() <= 15) {
            shipment.setSenderTelephone(senderPhone);
            changed = true;
        }
        
        if (receiverName != null && !receiverName.trim().isEmpty() && receiverName.trim().length() >= 3) {
            shipment.setReceiver(receiverName);
            changed = true;
        }
        
        if (receiverPhone != null && !receiverPhone.trim().isEmpty() && receiverPhone.trim().length() >= 10 && receiverPhone.trim().length() <= 15) {
            shipment.setReceiverTelephone(receiverPhone);
            changed = true;
        }
        
        // ✅ Update customs data for international shipments
        if (shipment instanceof InternationalShipment && customsData != null) {
            InternationalShipment internationalShip = (InternationalShipment) shipment;
            internationalShip.setCustomsData(customsData);
            changed = true;
        }
        
        // ✅ Update parcels (remove old, add new)
        if (parcelIds != null) {
            System.out.println("🔍 Updating parcels for shipment");
            
            // Remove all current parcels (set their status back to REGISTERED)
            List<Parcel> currentParcels = new ArrayList<>(shipment.getItemList());
            for (Parcel parcel : currentParcels) {
                System.out.println("🔍 Removing parcel: " + parcel.getID());
                shipment.removeParcel(parcel);
                parcelService.updateParcelStatus(parcel.getID(), ParcelSystemStatus.REGISTERED);
            }
            
            // Add new parcels
            List<Parcel> resolvedParcels = new ArrayList<>();
            for (String parcelId : parcelIds) {
                System.out.println("🔍 Processing parcel ID: " + parcelId);
                
                Optional<Parcel> parcelOpt = parcelService.getParcelById(parcelId);
                if (!parcelOpt.isPresent()) {
                    System.out.println("❌ Parcel not found: " + parcelId);
                    throw new IllegalArgumentException("Parcel dengan ID '" + parcelId + "' tidak ditemukan.");
                }
                
                Parcel parcel = parcelOpt.get();
                System.out.println("✅ Found parcel: " + parcel.getID() + " with status: " + parcel.getStatus());
                
                if (parcel.getStatus() != ParcelSystemStatus.REGISTERED) {
                    System.out.println("❌ Parcel has wrong status: " + parcel.getStatus());
                    throw new IllegalArgumentException("Parcel dengan ID '" + parcelId + "' tidak tersedia (status: " + parcel.getStatus() + ").");
                }
                
                resolvedParcels.add(parcel);
            }
            
            // Add resolved parcels to shipment
            for (Parcel parcel : resolvedParcels) {
                System.out.println("🔍 Adding parcel to shipment: " + parcel.getID());
                shipment.addParcel(parcel);
            }
            
            changed = true;
            System.out.println("✅ Updated shipment parcels: " + resolvedParcels.size() + " parcels");
        }
        
        if (changed) {
            shipment.updateStatus(shipment.getStatus(), "Detail pengiriman diperbarui.");
            Shipment savedShipment = shipmentRepository.save(shipment);
            System.out.println("✅ Shipment updated successfully");
            return Optional.of(savedShipment);
        }
        
        return Optional.of(shipment);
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