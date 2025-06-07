package com.owca.logistics.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import com.owca.logistics.builder.ShipmentBuilder;
import com.owca.logistics.enums.ParcelSystemStatus;
import com.owca.logistics.enums.ShipmentStatus;
import com.owca.logistics.enums.ShipmentType; // Untuk mengambil info Kurir
import com.owca.logistics.enums.UserRole; // Jika diperlukan
import com.owca.logistics.exception.OperationNotAllowedException;
import com.owca.logistics.model.Courier;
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
    private final ICourierService courierService;

    public ShipmentService(IShipmentRepository shipmentRepository,
                           IParcelService parcelService,
                           IUserRepository userRepository,
                           IAuthenticationService authenticationService,
                           ICourierService courierService) {
        this.shipmentRepository = shipmentRepository;
        this.parcelService = parcelService;
        this.userRepository = userRepository;
        this.authenticationService = authenticationService;
        this.courierService = courierService;
    }

    @Override
    public Shipment createNewShipment(String shipmentID, String noResi, String destAddress, ShipmentType type,
    String senderName, String senderPhone, String receiverName, String receiverPhone,
    List<String> parcelIds, CustomsData customsData, String assignedCourierId) {
        
        // DEBUG: Log incoming parameters
        System.out.println("🔍 createNewShipment called with courier assignment:");
        System.out.println("  - shipmentID: " + shipmentID);
        System.out.println("  - assignedCourierId: " + (assignedCourierId != null ? assignedCourierId : "null"));
        System.out.println("  - parcelIds: " + (parcelIds != null ? parcelIds : "null"));
        System.out.println("  - parcelIds size: " + (parcelIds != null ? parcelIds.size() : "N/A"));

        // ✅ Validate courier if provided
        if (assignedCourierId != null && !assignedCourierId.trim().isEmpty()) {
            try {
                Optional<Courier> courierOpt = courierService.getCourierById(assignedCourierId);
                if (!courierOpt.isPresent() || !courierOpt.get().isActive()) {
                    throw new IllegalArgumentException("Courier tidak ditemukan atau tidak aktif: " + assignedCourierId);
                }
                System.out.println("✅ Validated courier: " + courierOpt.get().getFullname());

            } catch (Exception e) {
                throw new IllegalArgumentException("Gagal memvalidasi courier: " + e.getMessage());
            }
        }

        // ✅ All existing validation (copy from original method)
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

        // ✅ Build shipment with courier assignment
        ShipmentBuilder builder = new ShipmentBuilder(shipmentID)
                .withNoResi(noResi)
                .withDestinationAddress(destAddress)
                .withType(type)
                .withSender(senderName, senderPhone)
                .withReceiver(receiverName, receiverPhone);

        // ✅ Add courier assignment if provided
        if (assignedCourierId != null && !assignedCourierId.trim().isEmpty()) {
            builder.withAssignedCourierId(assignedCourierId);
            builder.withStatus(ShipmentStatus.SHIPMENT_PENDING);
            System.out.println("✅ Added courier to builder: " + assignedCourierId);
        }

        if (type == ShipmentType.INTERNATIONAL) {
            builder.withCustomsData(customsData);
        }

        // ✅ Handle parcels (copy existing logic)
        List<Parcel> resolvedParcels = new ArrayList<>();
        if (parcelIds != null && !parcelIds.isEmpty()) {
            System.out.println("🔍 Processing " + parcelIds.size() + " parcel IDs: " + parcelIds);
            
            for (String parcelId : parcelIds) {
                System.out.println("🔍 Processing parcel ID: " + parcelId);
                
                Optional<Parcel> parcelOpt = parcelService.getParcelById(parcelId);
                
                if (!parcelOpt.isPresent()) {
                    System.out.println("❌ Parcel not found: " + parcelId);
                    throw new IllegalArgumentException("Parcel dengan ID '" + parcelId + "' tidak ditemukan atau statusnya bukan UNREGISTERED.");
                }
                
                Parcel parcel = parcelOpt.get();
                System.out.println("✅ Found parcel: " + parcel.getID() + " with status: " + parcel.getStatus());
                
                if (parcel.getStatus() != ParcelSystemStatus.UNREGISTERED) {
                    System.out.println("❌ Parcel has wrong status: " + parcel.getStatus() + " (expected UNREGISTERED)");
                    throw new IllegalArgumentException("Parcel dengan ID '" + parcelId + "' tidak ditemukan atau statusnya bukan UNREGISTERED.");
                }
                
                resolvedParcels.add(parcel);
                System.out.println("✅ Added parcel to resolved list: " + parcel.getID());
            }
        } else {
            System.out.println("⚠️ No parcel IDs provided to service (parcelIds is null or empty)");
        }

        System.out.println("🔍 Total resolved parcels: " + resolvedParcels.size());

        Shipment newShipment = builder.build();
        
        // ✅ Add parcels after shipment creation
        if (!resolvedParcels.isEmpty()) {
            System.out.println("🔍 Adding " + resolvedParcels.size() + " parcels to shipment");
            
            for(Parcel p : resolvedParcels) {
                System.out.println("🔍 Adding parcel: " + p.getID() + " (current status: " + p.getStatus() + ")");
                newShipment.addParcel(p);
                parcelService.updateParcelStatus(p.getID(), ParcelSystemStatus.REGISTERED); // Set status to REGISTERED
                System.out.println("✅ Parcel added, new status: " + p.getStatus());
            }
            
            System.out.println("✅ All parcels added to shipment");
        } else {
            System.out.println("⚠️ No resolved parcels to add to shipment");
        }

        // ✅ Enhanced logging for courier assignment
        System.out.println("🔍 Final shipment state before save:");
        System.out.println("  - Parcel count: " + newShipment.getItemList().size());
        System.out.println("  - Assigned courier: " + (newShipment.hasAssignedCourier() ? newShipment.getAssignedCourierId() : "None"));
        
        if (newShipment.getItemList().size() > 0) {
            System.out.println("📦 Parcels in shipment before save:");
            for (Parcel p : newShipment.getItemList()) {
                p.setStatus(ParcelSystemStatus.REGISTERED); // Set status to REGISTERED
                System.out.println("  - " + p.getID() + " (" + p.getStatus() + ")");
            }
        }
        
        // ✅ Save and return
        Shipment savedShipment = shipmentRepository.save(newShipment);
        
        System.out.println("✅ Saved shipment:");
        System.out.println("  - ID: " + savedShipment.getShipmentID());
        System.out.println("  - Parcel count: " + savedShipment.getItemList().size());
        System.out.println("  - Assigned courier: " + (savedShipment.hasAssignedCourier() ? savedShipment.getAssignedCourierId() : "None"));
        
        return savedShipment;
    }

    //  Keep the original method and delegate to new method
    @Override
    public Shipment createNewShipment(String shipmentID, String noResi, String destAddress, ShipmentType type,
    String senderName, String senderPhone, String receiverName, String receiverPhone,
    List<String> parcelIds, CustomsData customsData) {
        
        // Delegate to the overloaded method with null courier
        return createNewShipment(shipmentID, noResi, destAddress, type, 
                            senderName, senderPhone, receiverName, receiverPhone, 
                            parcelIds, customsData, null);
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
            // ini kalo dia cuma bisa ubah ke SHIPPED.. gabisa ganti ke PROCESSING
            if (shipment.getStatus() == ShipmentStatus.SHIPMENT_AWAITING_COURIER || shipment.getStatus() == ShipmentStatus.SHIPMENT_PROCESSING) {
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
            parcelService.updateParcelStatus(parcelId, ParcelSystemStatus.UNREGISTERED);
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

        // Gua ubah biar yg diambil tuh yg di assign, krn apa aja yg di assign tuh bisa diliat kurir.
        return shipmentRepository.findAll().stream()
                .filter(s -> courierId.equals(s.getAssignedCourierId()))
                .collect(Collectors.toList());
    }

    @Override
    public Optional<Shipment> updateShipment(String shipmentId, String noResi, String destAddress, ShipmentType type,
                                            String senderName, String senderPhone, String receiverName, String receiverPhone,
                                            List<String> parcelIds, CustomsData customsData, String assignedCourierId) {
        ensureAdminPrivileges("mengupdate pengiriman");
        
        System.out.println("🔍 updateShipment called for: " + shipmentId);
        System.out.println("  - parcelIds: " + (parcelIds != null ? parcelIds : "null"));
        System.out.println("  - parcelIds size: " + (parcelIds != null ? parcelIds.size() : "N/A"));
        System.out.println("  - assignedCourierId: " + (assignedCourierId != null ? assignedCourierId : "null"));
        
        // ✅ Validate courier if provided
        if (assignedCourierId != null && !assignedCourierId.trim().isEmpty()) {
            try {
                Optional<Courier> courierOpt = courierService.getCourierById(assignedCourierId);
                if (!courierOpt.isPresent() || !courierOpt.get().isActive()) {
                    throw new IllegalArgumentException("Courier tidak ditemukan atau tidak aktif: " + assignedCourierId);
                }
                System.out.println("✅ Validated courier: " + courierOpt.get().getFullname());
            } catch (Exception e) {
                throw new IllegalArgumentException("Gagal memvalidasi courier: " + e.getMessage());
            }
        }
        
        Optional<Shipment> shipmentOpt = shipmentRepository.findById(shipmentId);
        if (!shipmentOpt.isPresent()) {
            return Optional.empty();
        }
        
        Shipment shipment = shipmentOpt.get();
        
        if (shipment.getStatus() != ShipmentStatus.SHIPMENT_PENDING && shipment.getStatus() != ShipmentStatus.SHIPMENT_FAILED && shipment.getStatus() != ShipmentStatus.SHIPMENT_AWAITING_COURIER) {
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
        
        // ✅ NEW: Update courier assignment
        String currentCourierId = shipment.getAssignedCourierId();
        
        // Handle courier assignment change
        if (assignedCourierId == null || assignedCourierId.trim().isEmpty()) {
            // Clear courier assignment
            if (currentCourierId != null) {
                shipment.setAssignedCourierId(null);
                changed = true;
                shipment.setStatus(ShipmentStatus.SHIPMENT_PENDING);
                shipment.updateStatus(shipment.getStatus(), "Deassigned courier from shipment"); // Reset status to PENDING
                System.out.println("🔄 Cleared courier assignment (was: " + currentCourierId + ")");
            }
        } else {
            // Set or change courier assignment
            if (!assignedCourierId.equals(currentCourierId)) {
                shipment.setAssignedCourierId(assignedCourierId);
                shipment.setStatus(ShipmentStatus.SHIPMENT_PENDING); // Set status to AWAITING_COURIER
                changed = true;
                shipment.updateStatus(shipment.getStatus(), "Shipment has been assigned to courier with ID: " + assignedCourierId + " - awaiting courier confirmation");
                System.out.println("✅ Updated courier assignment: " + currentCourierId + " → " + assignedCourierId);
            }
        }
        
        // ✅ Update parcels (existing logic)
        if (parcelIds != null) {
            System.out.println("🔍 Updating parcels for shipment");
            
            // Remove all current parcels (set their status back to UNREGISTERED)
            List<Parcel> currentParcels = new ArrayList<>(shipment.getItemList());
            for (Parcel parcel : currentParcels) {
                System.out.println("🔍 Removing parcel: " + parcel.getID());
                shipment.removeParcel(parcel);
                parcelService.updateParcelStatus(parcel.getID(), ParcelSystemStatus.UNREGISTERED);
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
                
                if (parcel.getStatus() != ParcelSystemStatus.UNREGISTERED) {
                    System.out.println("❌ Parcel has wrong status: " + parcel.getStatus());
                    throw new IllegalArgumentException("Parcel dengan ID '" + parcelId + "' tidak tersedia (status: " + parcel.getStatus() + ").");
                }
                
                resolvedParcels.add(parcel);
            }
            
            // Add resolved parcels to shipment
            for (Parcel parcel : resolvedParcels) {
                System.out.println("🔍 Adding parcel to shipment: " + parcel.getID());
                shipment.addParcel(parcel);
                parcelService.updateParcelStatus(parcel.getID(), ParcelSystemStatus.REGISTERED); // Set status to REGISTERED
            }
            
            changed = true;
            System.out.println("✅ Updated shipment parcels: " + resolvedParcels.size() + " parcels");
        }
        
        if (changed) {
            shipment.updateStatus(shipment.getStatus(), "Updated shipment detail");
            Shipment savedShipment = shipmentRepository.save(shipment);
            System.out.println("✅ Shipment updated successfully");
            System.out.println("  - Final courier: " + (savedShipment.hasAssignedCourier() ? savedShipment.getAssignedCourierId() : "None"));
            return Optional.of(savedShipment);
        }
        
        return Optional.of(shipment);
    }

    // ✅ Keep the original method for backward compatibility
    @Override
    public Optional<Shipment> updateShipment(String shipmentId, String noResi, String destAddress, ShipmentType type,
                                            String senderName, String senderPhone, String receiverName, String receiverPhone,
                                            List<String> parcelIds, CustomsData customsData) {
        
        // Delegate to the overloaded method with null courier (no change)
        return updateShipment(shipmentId, noResi, destAddress, type, 
                            senderName, senderPhone, receiverName, receiverPhone, 
                            parcelIds, customsData, null);
    }

    @Override
    public Optional<Shipment> editShipmentDetails(String shipmentId, String destAddress, String senderName, String senderPhone, String receiverName, String receiverPhone, CustomsData customsData) {
        ensureAdminPrivileges("mengedit detail pengiriman");
        Optional<Shipment> shipmentOpt = shipmentRepository.findById(shipmentId);
        if (!shipmentOpt.isPresent()) {
            return Optional.empty();
        }
        Shipment shipment = shipmentOpt.get();

        if (shipment.getStatus() != ShipmentStatus.SHIPMENT_PENDING && shipment.getStatus() != ShipmentStatus.SHIPMENT_FAILED && shipment.getStatus() != ShipmentStatus.SHIPMENT_AWAITING_COURIER) {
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
            shipment.updateStatus(shipment.getStatus(), "Updated shipment detail");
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

    public String generateNextShipmentId() {
        List<String> existingIds = getAllShipments().stream()
            .map(Shipment::getShipmentID)
            .filter(id -> id != null && id.startsWith("SHP"))
            .collect(Collectors.toList());

        int maxId = 0;
        
        for (String id : existingIds) {
            try {
                int idNum = Integer.parseInt(id.substring(3));
                maxId = Math.max(maxId, idNum);
            } catch (NumberFormatException | IndexOutOfBoundsException e) {
                
            }
        }
        return "SHP" + String.format("%04d", maxId + 1);
    }

    public String generateNextTrackingNumber() {
        List<String> existingNums = getAllShipments().stream()
            .map(Shipment::getNoResi)
            .filter(num -> num != null && num.startsWith("SPX"))
            .collect(Collectors.toList());
        
        int maxNum = 0;

        for (String num : existingNums) {
            try {
                int seqNum = Integer.parseInt(num.substring(9));
                maxNum = Math.max(maxNum, seqNum);
            } catch (NumberFormatException | IndexOutOfBoundsException e) {
                // Jika ada format yang tidak sesuai, abaikan
            }
        }

        LocalDate today = LocalDate.now();
        String dateComponent = today.format(DateTimeFormatter.ofPattern("ddMMyy"));
        return "SPX" + dateComponent + String.format("%05d", maxNum + 1);
    }
}