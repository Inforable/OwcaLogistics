package com.owca.logistics.service;

import java.util.HashMap;
import java.util.List; // Import ParcelBuilder
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import com.owca.logistics.builder.ParcelBuilder;
import com.owca.logistics.enums.ParcelSystemStatus;
import com.owca.logistics.model.Dimension; // Gunakan Interface
import com.owca.logistics.model.Parcel; // Jika diperlukan
import com.owca.logistics.repository.IParcelRepository;

public class ParcelService implements IParcelService {

    private final IParcelRepository parcelRepository;
    // private final IAuthenticationService authenticationService; // Jika perlu cek hak akses Admin

    private Map<String, String> parcelReservations = new HashMap<>(); // parcelId -> shipmentId being edited

    public ParcelService(IParcelRepository parcelRepository /*, IAuthenticationService authService */) {
        if (parcelRepository == null) {
            throw new IllegalArgumentException("ParcelRepository tidak boleh null.");
        }
        this.parcelRepository = parcelRepository;
        // this.authenticationService = authService;
    }

    @Override
    public Parcel registerNewParcel(String parcelId, float p, float l, float t, String unit, float weight, String itemType, String description) {
        // Validasi dasar untuk ID (builder juga melakukan validasi, tapi service bisa menambah lapisan)
        if (parcelId == null || parcelId.trim().isEmpty()) {
            throw new IllegalArgumentException("Parcel ID tidak boleh kosong.");
        }
        if (parcelRepository.existsById(parcelId)) {
            throw new IllegalArgumentException("Parcel ID '" + parcelId + "' sudah digunakan.");
        }
        // Validasi lain bisa ditambahkan di sini jika perlu sebelum memanggil builder,
        // atau biarkan builder yang melakukan validasi internalnya.

        ParcelBuilder builder = new ParcelBuilder(parcelId)
                .withDimensions(p, l, t)
                .withWeight(weight)
                .withItemType(itemType);

        if (unit != null && !unit.trim().isEmpty()) {
            builder.withUnit(unit);
        }

        if (description != null && !description.trim().isEmpty()) {
            builder.withDescription(description);
        }

        Parcel newParcel = builder.build();
        // Status default UNREGISTERED sudah diatur oleh konstruktor Parcel yang dipanggil builder.
        return parcelRepository.save(newParcel);
    }

    @Override
    public Optional<Parcel> getParcelById(String parcelId) {
        if (parcelId == null || parcelId.trim().isEmpty()) {
            return Optional.empty();
        }
        return parcelRepository.findById(parcelId);
    }

    @Override
    public List<Parcel> getAllParcels() {
        return parcelRepository.findAll();
    }

    @Override
    public Optional<Parcel> updateParcelDetails(String parcelId, Dimension newDimension, Float newWeight, String newItemType, String newDescription) {
        // ensureAdminPrivileges(); // Hanya admin yang boleh update? Tergantung aturan bisnis.

        if (parcelId == null || parcelId.trim().isEmpty()) {
            throw new IllegalArgumentException("Parcel ID tidak boleh kosong untuk pembaruan.");
        }

        Optional<Parcel> parcelOpt = parcelRepository.findById(parcelId);
        if (!parcelOpt.isPresent()) {
            return Optional.empty(); // Parsel tidak ditemukan
        }

        Parcel parcelToUpdate = parcelOpt.get();

        // Parsel hanya boleh diubah detailnya jika statusnya masih REGISTERED
        if (parcelToUpdate.getStatus() != ParcelSystemStatus.REGISTERED) {
            throw new IllegalStateException("Detail parsel tidak dapat diubah karena statusnya bukan REGISTERED. Status saat ini: " + parcelToUpdate.getStatus());
        }

        boolean changed = false;
        if (newDimension != null) {
            // Validasi dimensi jika perlu (misalnya, p,l,t > 0)
            if (newDimension.getP() <= 0 || newDimension.getL() <= 0 || newDimension.getT() <= 0) {
                throw new IllegalArgumentException("Dimensi (p, l, t) harus positif.");
            }
            parcelToUpdate.setDimension(newDimension);
            changed = true;
        }
        if (newWeight != null) {
            if (newWeight <= 0) {
                throw new IllegalArgumentException("Berat harus positif.");
            }
            parcelToUpdate.setWeight(newWeight);
            changed = true;
        }
        if (newItemType != null && !newItemType.trim().isEmpty()) {
            parcelToUpdate.setItemType(newItemType);
            changed = true;
        } else if (newItemType != null && newItemType.trim().isEmpty()) {
             throw new IllegalArgumentException("Jenis barang tidak boleh string kosong jika diubah.");
        }

        if (newDescription != null && !newDescription.trim().isEmpty()) {
            parcelToUpdate.setDescription(newDescription);
            changed = true;
        } // Kalo kosong brati gk ngubah desc

        if (changed) {
            return Optional.of(parcelRepository.save(parcelToUpdate));
        }
        return Optional.of(parcelToUpdate); // Kembalikan objek yang sama jika tidak ada perubahan
    }

    @Override
    public boolean deleteParcel(String parcelId) {
        // ensureAdminPrivileges(); // Hanya admin yang boleh delete?

        if (parcelId == null || parcelId.trim().isEmpty()) {
            return false;
        }
        Optional<Parcel> parcelOpt = parcelRepository.findById(parcelId);
        if (parcelOpt.isPresent()) {
            Parcel parcel = parcelOpt.get();
            // Sesuai spesifikasi: "Parsel yang belum ditetapkan pada suatu pengiriman dapat dipilih untuk ditambahkan"
            // Ini mengimplikasikan parsel dengan status REGISTERED belum terikat.
            // Hanya parsel dengan status REGISTERED yang boleh dihapus.
            if (parcel.getStatus() == ParcelSystemStatus.REGISTERED) {
                parcelRepository.deleteById(parcelId);
                return true;
            } else {
                // Melempar exception atau mengembalikan false jika parsel tidak bisa dihapus
                throw new IllegalStateException("Parcel tidak dapat dihapus karena sudah terkait dengan pengiriman atau statusnya bukan REGISTERED. Status saat ini: " + parcel.getStatus());
                // return false;
            }
        }
        return false; // Parsel tidak ditemukan
    }

    @Override
    public List<Parcel> getUnassignedParcels() {
        // Menggunakan metode spesifik dari IParcelRepository jika ada,
        // atau filter di sini.
        // Asumsi IParcelRepository memiliki: List<Parcel> findByStatus(ParcelSystemStatus status);
        // atau List<Parcel> findUnassignedParcels();
        return parcelRepository.findUnassignedParcels(); // Lebih baik jika ada metode ini di repo
        // Alternatif jika tidak ada metode spesifik di repo:
        // return parcelRepository.findAll().stream()
        //         .filter(p -> p.getStatus() == ParcelSystemStatus.REGISTERED)
        //         .collect(Collectors.toList());
    }

    @Override
    public Optional<Parcel> updateParcelStatus(String parcelId, ParcelSystemStatus newStatus) {
        if (parcelId == null || parcelId.trim().isEmpty() || newStatus == null) {
            throw new IllegalArgumentException("Parcel ID dan status baru tidak boleh null/kosong.");
        }
        Optional<Parcel> parcelOpt = parcelRepository.findById(parcelId);
        if (parcelOpt.isPresent()) {
            Parcel parcel = parcelOpt.get();
            // Di sini bisa ditambahkan logika validasi transisi status jika diperlukan
            // Misalnya, parsel tidak bisa langsung dari REGISTERED menjadi DELIVERED_WITH_SHIPMENT
            parcel.setStatus(newStatus);
            parcelRepository.save(parcel);
            return Optional.of(parcel);
        }
        return Optional.empty();
    }
    

    // private void ensureAdminPrivileges() {
    //     if (!authenticationService.isAuthenticated() ||
    //         authenticationService.getCurrentUserRole() != UserRole.ADMIN) {
    //         throw new OperationNotAllowedException("Operasi ini hanya diizinkan untuk Admin.");
    //     }
    // }
    public String generateNextParcelId() {
        List<String> existingIds = getAllParcels().stream()
            .map(Parcel::getID)
            .filter(id -> id != null && id.startsWith("PCL"))
            .collect(Collectors.toList());

        int maxId = 0;
        
        for (String id : existingIds) {
            try {
                int idNum = Integer.parseInt(id.substring(3));
                maxId = Math.max(maxId, idNum);
            } catch (NumberFormatException | IndexOutOfBoundsException e) {
                
            }
        }
        return "PCL" + String.format("%04d", maxId + 1);
    }

    public void reserveParcelForShipment(String parcelId, String shipmentId) {
        parcelReservations.put(parcelId, shipmentId);
    }

    public void clearParcelReservations(String shipmentId) {
        parcelReservations.entrySet().removeIf(entry -> entry.getValue().equals(shipmentId));
    }

    public List<Parcel> getAvailableParcelsForShipment(String currentShipmentId) {
        // Get all parcels
        List<Parcel> allParcels = parcelRepository.findAll();
        
        return allParcels.stream()
            .filter(parcel -> {
                // Show if:
                // 1. Parcel is UNREGISTERED, AND
                // 2. Not reserved by another shipment being edited
                boolean isAvailable = parcel.getStatus() == ParcelSystemStatus.UNREGISTERED;
                boolean isReservedForOthers = parcelReservations.containsKey(parcel.getID()) && 
                                             !parcelReservations.get(parcel.getID()).equals(currentShipmentId);
                
                return isAvailable && !isReservedForOthers;
            })
            .collect(Collectors.toList());
    }

    public Parcel registerParcelFromBarcode(String barcode, String itemType, String description) {
        // Generate ID parcel otomatis
        String parcelId = generateNextParcelId();
        
        // Set dimensi dan berat default berdasarkan item type
        float[] defaultDims = getDefaultDimensionsByItemType(itemType);
        float defaultWeight = getDefaultWeightByItemType(itemType);
        
        return registerNewParcel(
            parcelId,
            defaultDims[0], // p
            defaultDims[1], // l 
            defaultDims[2], // t
            "cm",
            defaultWeight,
            itemType,
            description != null ? description : "Scanned: " + barcode
        );
    }

    private float[] getDefaultDimensionsByItemType(String itemType) {
        // Default dimensions [p, l, t] based on item type
        switch (itemType.toLowerCase()) {
            case "electronics":
                return new float[]{15.0f, 10.0f, 3.0f};
            case "clothing":
                return new float[]{30.0f, 25.0f, 5.0f};
            case "books":
                return new float[]{20.0f, 15.0f, 2.0f};
            case "footwear":
                return new float[]{35.0f, 20.0f, 12.0f};
            default:
                return new float[]{20.0f, 15.0f, 5.0f}; // default
        }
    }

    private float getDefaultWeightByItemType(String itemType) {
        // Default weight in kg based on item type
        switch (itemType.toLowerCase()) {
            case "electronics":
                return 0.5f;
            case "clothing":
                return 0.3f;
            case "books":
                return 0.4f;
            case "footwear":
                return 1.0f;
            default:
                return 0.5f; // default
        }
    }
}
