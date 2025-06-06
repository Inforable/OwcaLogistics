package com.owca.logistics.datastore;

import java.io.File; // atau javax.xml.bind.* untuk Java 8
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import com.owca.logistics.model.*;
import com.owca.logistics.enums.*;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Marshaller;
import jakarta.xml.bind.Unmarshaller;

public class XmlDataStoreAdapter<T> implements IDataStoreAdapter<T> {

    /**
     * Menyimpan list data objek ke file XML.
     *
     * @param data     List objek yang akan disimpan.
     * @param filePath Path lengkap ke file tujuan.
     */
    @Override
    public void save(List<T> data, String filePath) {
        if (data == null) {
            System.err.println("Peringatan: Data untuk disimpan adalah null. File XML tidak akan diubah: " + filePath);
            return;
        }
        
        // Special case for User objects
        if (!data.isEmpty() && data.get(0) instanceof User) {
            saveUsersDirectly(data, filePath);
            return;
        }
        
        // Special case for Shipment objects
        if (!data.isEmpty() && data.get(0) instanceof Shipment) {
            saveShipmentsDirectly(data, filePath);
            return;
        }
        
        // Original save code for other types
        try {
            // Membuat direktori induk jika belum ada
            Path parentDir = Paths.get(filePath).getParent();
            if (parentDir != null && !Files.exists(parentDir)) {
                Files.createDirectories(parentDir);
            }

            // Kita memerlukan elementClass untuk membuat JAXBContext dengan benar jika list kosong.
            // Namun, jika list tidak kosong, kita bisa mendapatkan kelas dari elemen pertama.
            // Untuk generalisasi, lebih baik jika elementClass juga tersedia di sini.
            // Kita asumsikan untuk save, kita bisa mendapatkan kelas dari item pertama jika ada.
            Class<?>[] classesToBeBound;
            if (!data.isEmpty()) {
                classesToBeBound = new Class<?>[]{ListWrapper.class, data.get(0).getClass()};
            } else {
                // Jika data kosong, kita tidak bisa tahu tipe T secara pasti untuk JAXBContext
                // Ini adalah batasan jika kita tidak meneruskan elementClass ke metode save.
                // Salah satu solusinya adalah selalu menyimpan ListWrapper kosong.
                classesToBeBound = new Class<?>[]{ListWrapper.class};
            }

            JAXBContext context = JAXBContext.newInstance(classesToBeBound);
            Marshaller marshaller = context.createMarshaller();

            marshaller.setAdapter(new DimensionAdapter());

            marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, Boolean.TRUE); // Untuk XML yang mudah dibaca

            ListWrapper<T> wrapper = new ListWrapper<>(data);

            try (FileWriter writer = new FileWriter(filePath)) {
                marshaller.marshal(wrapper, writer);
            }

        } catch (JAXBException e) {
            System.err.println("Gagal melakukan marshalling data ke XML untuk file: " + filePath + " - Pesan: " + e.getMessage());
            e.printStackTrace(); // Lebih detail untuk debugging
        } catch (IOException e) {
            System.err.println("Gagal menulis data ke file XML: " + filePath + " - Pesan: " + e.getMessage());
        }
    }

    /**
     * Memuat list data objek dari file XML.
     *
     * @param filePath     Path lengkap ke file sumber.
     * @param elementClass Kelas dari elemen individu dalam list (misalnya, Courier.class).
     * Ini penting untuk JAXBContext.
     * @return List objek yang dimuat. Mengembalikan list kosong jika file tidak ada, kosong, atau terjadi error.
     */
    @Override
    @SuppressWarnings("unchecked") // Untuk cast dari Unmarshaller
    public List<T> load(String filePath, Class<T> elementClass) {
        if (User.class.equals(elementClass)) {
                return loadUsersDirectly(filePath, elementClass);
            }
        
        if (Shipment.class.equals(elementClass)) {
            return loadShipmentsDirectly(filePath, elementClass);
        }
        
        File file = new File(filePath);
        if (!file.exists() || file.length() == 0) {
            return new ArrayList<>();
        }
        try {
            System.out.println("XML file path: " + filePath);
            System.out.println("Expected element class: " + elementClass.getName());
            
            JAXBContext context = JAXBContext.newInstance(
                ListWrapper.class, User.class, Admin.class,
                Courier.class, CustomsData.class, Dimension.class,
                DomesticShipment.class, InternationalShipment.class,
                Notification.class, Parcel.class, SearchCriteria.class,
                Shipment.class, ShipmentLog.class, elementClass
            );
            
            Unmarshaller unmarshaller = context.createUnmarshaller();

            unmarshaller.setAdapter(new DimensionAdapter());
            System.out.println("DimensionAdapter registered for class: " + Dimension.class.getName());

            try (FileReader reader = new FileReader(filePath)) {
                ListWrapper<?> wrapper = (ListWrapper<?>) unmarshaller.unmarshal(reader);
                
                System.out.println("Unmarshalled wrapper: " + (wrapper != null ? "not null" : "null"));
                if (wrapper != null && wrapper.getItems() != null) {
                    System.out.println("Items found: " + wrapper.getItems().size());
                    
                    // Show first item class
                    if (!wrapper.getItems().isEmpty()) {
                        Object firstItem = wrapper.getItems().get(0);
                        System.out.println("First item class: " + 
                            (firstItem != null ? firstItem.getClass().getName() : "null"));
                    }
                }

                if (wrapper != null && wrapper.getItems() != null) {
                    List<T> result = new ArrayList<>();
                    
                    // Explicitly cast each element to the correct type
                    for (Object item : wrapper.getItems()) {
                        if (elementClass.isInstance(item)) {
                            result.add(elementClass.cast(item));
                        } else {
                            System.err.println("Warning: Item in XML is not of expected type: " + 
                                (item != null ? item.getClass() : "null") + ", expected: " + elementClass);
                        }
                    }
                    return result;
                }
                return new ArrayList<>();
            }

        } catch (JAXBException e) {
            System.err.println("Gagal melakukan unmarshalling data dari XML untuk file: " + filePath + " - File mungkin korup atau format tidak sesuai. - Pesan: " + e.getMessage());
            e.printStackTrace(); // Lebih detail untuk debugging
        } catch (IOException e) {
            System.err.println("Gagal membaca data dari file XML: " + filePath + " - Pesan: " + e.getMessage());
        }
        return new ArrayList<>();
    }

    @SuppressWarnings("unchecked")
    private List<T> loadUsersDirectly(String filePath, Class<T> elementClass) {
        try {
            List<T> result = new ArrayList<>();
            File file = new File(filePath);
            
            if (!file.exists()) {
                return result;
            }
            
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(file);
            
            NodeList userNodes = doc.getElementsByTagName("user");
            for (int i = 0; i < userNodes.getLength(); i++) {
                Element userElement = (Element) userNodes.item(i);
                String type = getTextContent(userElement, "userConcreteType");
                
                User user = null;
                if ("admin".equals(type)) {
                    user = new Admin();
                } else if ("courier".equals(type)) {
                    user = new Courier();
                }
                
                if (user != null && elementClass.isInstance(user)) {
                    // Set all properties
                    mapUserFromXml(userElement, user);
                    result.add(elementClass.cast(user));
                }
            }
            
            return result;
        } catch (Exception e) {
            System.err.println("Error loading users directly: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    private void mapUserFromXml(Element el, User user) {
        // Set all common properties
        if (getTextContent(el, "userId") != null)
            user.setUserId(getTextContent(el, "userId"));
        if (getTextContent(el, "fullname") != null)
            user.setFullname(getTextContent(el, "fullname"));
        if (getTextContent(el, "role") != null) {
            String roleStr = getTextContent(el, "role");
            try {
                user.setRole(UserRole.valueOf(roleStr));
            } catch (IllegalArgumentException e) {
                // Fallback to manual handling
                if ("ADMIN".equals(roleStr)) {
                    user.setRole(UserRole.ADMIN);
                } else if ("COURIER".equals(roleStr)) {
                    user.setRole(UserRole.COURIER);
                }
            }
        }
        
        // Handle lastLogin
        String lastLoginStr = getTextContent(el, "lastLogin");
        if (lastLoginStr != null && !lastLoginStr.isEmpty()) {
            try {
                user.setLastLogin(LocalDateTime.parse(lastLoginStr));
            } catch (Exception e) {
                System.err.println("Failed to parse lastLogin: " + lastLoginStr);
            }
        }
        
        // Handle isActive
        String isActiveStr = getTextContent(el, "isActive");
        if (isActiveStr != null) {
            user.setActive(Boolean.parseBoolean(isActiveStr));
        }
        
        // Add subclass-specific properties
        if (user instanceof Admin) {
            Admin admin = (Admin) user;
            if (getTextContent(el, "username") != null)
                admin.setUsername(getTextContent(el, "username"));
            if (getTextContent(el, "password") != null)
                admin.setPassword(getTextContent(el, "password"));
        } 
        else if (user instanceof Courier) {
            Courier courier = (Courier) user;
            
            // Handle gender
            String genderStr = getTextContent(el, "gender");
            if (genderStr != null && !genderStr.isEmpty()) {
                try {
                    courier.setGender(Gender.valueOf(genderStr));
                } catch (Exception e) {
                    System.err.println("Invalid gender value: " + genderStr);
                }
            }
            
            // Handle birthDate
            String birthDateStr = getTextContent(el, "birthDate");
            if (birthDateStr != null && !birthDateStr.isEmpty()) {
                try {
                    courier.setBirthDate(LocalDate.parse(birthDateStr));
                } catch (Exception e) {
                    System.err.println("Failed to parse birthDate: " + birthDateStr);
                }
            }
            
            // Handle profile pic path
            if (getTextContent(el, "profilPicPath") != null)
                courier.setProfilPicPath(getTextContent(el, "profilPicPath"));
        }
    }

    private String getTextContent(Element el, String name) {
        NodeList nodes = el.getElementsByTagName(name);
        if (nodes.getLength() > 0) {
            return nodes.item(0).getTextContent();
        }
        return null;
    }

    private <U extends User> void saveUsersDirectly(List<T> data, String filePath) {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.newDocument();
            
            // Create root elements
            Element rootElement = doc.createElement("list-wrapper");
            doc.appendChild(rootElement);
            
            Element itemsElement = doc.createElement("items");
            rootElement.appendChild(itemsElement);
            
            // Add each user
            for (T item : data) {
                if (item instanceof User) {
                    User user = (User) item;
                    Element userElement = doc.createElement("user");
                    itemsElement.appendChild(userElement);
                    
                    // Add common fields
                    addElement(doc, userElement, "userId", user.getUserId());
                    addElement(doc, userElement, "fullname", user.getFullname());
                    addElement(doc, userElement, "role", user.getRole() != null ? user.getRole().toString() : null);
                    addElement(doc, userElement, "lastLogin", user.getLastLogin() != null ? user.getLastLogin().toString() : null);
                    addElement(doc, userElement, "isActive", String.valueOf(user.isActive()));
                    
                    // Add type-specific fields
                    if (user instanceof Admin) {
                        Admin admin = (Admin) user;
                        addElement(doc, userElement, "username", admin.getUsername());
                        addElement(doc, userElement, "password", admin.getPassword());
                    } else if (user instanceof Courier) {
                        Courier courier = (Courier) user;
                        addElement(doc, userElement, "gender", courier.getGender() != null ? courier.getGender().toString() : null);
                        addElement(doc, userElement, "birthDate", courier.getBirthDate() != null ? courier.getBirthDate().toString() : null);
                        addElement(doc, userElement, "profilPicPath", courier.getProfilPicPath());
                    }
                    
                    // Always add this for proper type resolution when loading
                    addElement(doc, userElement, "userConcreteType", user.getUserConcreteType());
                }
            }
            
            // Write to file
            TransformerFactory transformerFactory = TransformerFactory.newInstance();
            Transformer transformer = transformerFactory.newTransformer();
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");
            transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "4");
            
            DOMSource source = new DOMSource(doc);
            StreamResult result = new StreamResult(new File(filePath));
            transformer.transform(source, result);
            
        } catch (Exception e) {
            System.err.println("Error saving users directly: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @SuppressWarnings("unchecked")
    private List<T> loadShipmentsDirectly(String filePath, Class<T> elementClass) {
        try {
            List<T> result = new ArrayList<>();
            File file = new File(filePath);
            
            if (!file.exists()) {
                return result;
            }
            
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(file);
            
            NodeList shipmentNodes = doc.getElementsByTagName("shipment");
            for (int i = 0; i < shipmentNodes.getLength(); i++) {
                Element shipmentElement = (Element) shipmentNodes.item(i);
                String type = getTextContent(shipmentElement, "shipmentConcreteType");
                
                Shipment shipment = null;
                if ("domestic".equals(type)) {
                    shipment = new DomesticShipment();
                } else if ("international".equals(type)) {
                    shipment = new InternationalShipment();
                }
                
                if (shipment != null && elementClass.isInstance(shipment)) {
                    mapShipmentFromXml(shipmentElement, shipment);
                    result.add(elementClass.cast(shipment));
                }
            }
            
            return result;
        } catch (Exception e) {
            System.err.println("Error loading shipments directly: " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    private void mapShipmentFromXml(Element el, Shipment shipment) {
        // Basic shipment properties
        if (getTextContent(el, "shipmentID") != null)
            shipment.setShipmentID(getTextContent(el, "shipmentID"));
        if (getTextContent(el, "noResi") != null)
            shipment.setNoResi(getTextContent(el, "noResi"));
        if (getTextContent(el, "destAddress") != null)
            shipment.setDestAddress(getTextContent(el, "destAddress"));
        if (getTextContent(el, "sender") != null)
            shipment.setSender(getTextContent(el, "sender"));
        if (getTextContent(el, "senderTelephone") != null)
            shipment.setSenderTelephone(getTextContent(el, "senderTelephone"));
        if (getTextContent(el, "receiver") != null)
            shipment.setReceiver(getTextContent(el, "receiver"));
        if (getTextContent(el, "receiverTelephone") != null)
            shipment.setReceiverTelephone(getTextContent(el, "receiverTelephone"));
        if (getTextContent(el, "assignedCourierId") != null)
            shipment.setAssignedCourierId(getTextContent(el, "assignedCourierId"));
        
        // Enum fields
        String typeStr = getTextContent(el, "type");
        if (typeStr != null) {
            try {
                shipment.setType(ShipmentType.valueOf(typeStr));
            } catch (IllegalArgumentException e) {
                System.err.println("Invalid shipment type: " + typeStr);
            }
        }
        
        String statusStr = getTextContent(el, "status");
        if (statusStr != null) {
            try {
                shipment.setStatus(ShipmentStatus.valueOf(statusStr));
            } catch (IllegalArgumentException e) {
                System.err.println("Invalid shipment status: " + statusStr);
            }
        }
        
        // Date fields
        String createdDateStr = getTextContent(el, "createdDate");
        if (createdDateStr != null && !createdDateStr.isEmpty()) {
            try {
                shipment.setCreatedDate(LocalDateTime.parse(createdDateStr));
            } catch (Exception e) {
                System.err.println("Failed to parse createdDate: " + createdDateStr);
            }
        }
        
        String updatedDateStr = getTextContent(el, "latestUpdatedDate");
        if (updatedDateStr != null && !updatedDateStr.isEmpty()) {
            try {
                shipment.setLatestUpdatedDate(LocalDateTime.parse(updatedDateStr));
            } catch (Exception e) {
                System.err.println("Failed to parse latestUpdatedDate: " + updatedDateStr);
            }
        }
        
        // Handle parcels list
        NodeList parcelNodes = el.getElementsByTagName("parcel");
        List<Parcel> parcels = new ArrayList<>();
        for (int i = 0; i < parcelNodes.getLength(); i++) {
            Element parcelEl = (Element) parcelNodes.item(i);
            Parcel parcel = mapParcelFromXml(parcelEl);
            if (parcel != null) {
                parcels.add(parcel);
            }
        }
        shipment.setItemList(parcels);
        
        // Handle logs list
        NodeList logNodes = el.getElementsByTagName("shipmentLog");
        List<ShipmentLog> logs = new ArrayList<>();
        for (int i = 0; i < logNodes.getLength(); i++) {
            Element logEl = (Element) logNodes.item(i);
            ShipmentLog log = mapShipmentLogFromXml(logEl);
            if (log != null) {
                logs.add(log);
            }
        }
        shipment.setLog(logs);
        
        // Handle subclass-specific fields
        if (shipment instanceof DomesticShipment) {
            DomesticShipment domestic = (DomesticShipment) shipment;
            // Add domestic-specific field mapping here if any
        } else if (shipment instanceof InternationalShipment) {
            InternationalShipment international = (InternationalShipment) shipment;
            // Handle customs data
            Element customsEl = (Element) el.getElementsByTagName("customsData").item(0);
            if (customsEl != null) {
                CustomsData customs = mapCustomsDataFromXml(customsEl);
                international.setCustomsData(customs);
            }
        }
    }

    private Parcel mapParcelFromXml(Element el) {
        try {
            Parcel parcel = new Parcel();
            if (getTextContent(el, "ID") != null)
                parcel.setID(getTextContent(el, "ID"));
            if (getTextContent(el, "description") != null)
                parcel.setDescription(getTextContent(el, "description"));
            
            String weightStr = getTextContent(el, "weight");
            if (weightStr != null) {
                parcel.setWeight(Float.parseFloat(weightStr));
            }
            
            // Handle dimension if present
            Element dimensionEl = (Element) el.getElementsByTagName("dimension").item(0);
            if (dimensionEl != null) {
                Dimension dimension = mapDimensionFromXml(dimensionEl);
                parcel.setDimension(dimension);
            }
            
            return parcel;
        } catch (Exception e) {
            System.err.println("Error mapping parcel from XML: " + e.getMessage());
            return null;
        }
    }

    private ShipmentLog mapShipmentLogFromXml(Element el) {
        try {
            String timestampStr = getTextContent(el, "timestamp");
            String statusStr = getTextContent(el, "status");
            String message = getTextContent(el, "message");
            
            LocalDateTime timestamp = LocalDateTime.parse(timestampStr);
            ShipmentStatus status = ShipmentStatus.valueOf(statusStr);
            
            return new ShipmentLog(timestamp, status, message);
        } catch (Exception e) {
            System.err.println("Error mapping shipment log from XML: " + e.getMessage());
            return null;
        }
    }

    private CustomsData mapCustomsDataFromXml(Element el) {
        try {
            String taxCode = getTextContent(el, "taxCode");
            String taxDocPath = getTextContent(el, "taxDocPath");
            
            if (taxCode != null || taxDocPath != null) {
                return new CustomsData(taxCode, taxDocPath);
            }
            
            return new CustomsData(); // Default constructor
        } catch (Exception e) {
            System.err.println("Error mapping customs data from XML: " + e.getMessage());
            return null;
        }
    }

    private Dimension mapDimensionFromXml(Element el) {
        try {
            String lengthStr = getTextContent(el, "length");
            String widthStr = getTextContent(el, "width");
            String heightStr = getTextContent(el, "height");
            
            if (lengthStr != null && widthStr != null && heightStr != null) {
                return new Dimension(
                    Float.parseFloat(lengthStr),
                    Float.parseFloat(widthStr),
                    Float.parseFloat(heightStr)
                );
            }
            return null;
        } catch (Exception e) {
            System.err.println("Error mapping dimension from XML: " + e.getMessage());
            return null;
        }
    }

    private void saveShipmentsDirectly(List<T> data, String filePath) {
        try {
            // Create directory if it doesn't exist
            Path parentDir = Paths.get(filePath).getParent();
            if (parentDir != null && !Files.exists(parentDir)) {
                Files.createDirectories(parentDir);
            }
            
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.newDocument();
            
            // Create root elements
            Element rootElement = doc.createElement("list-wrapper");
            doc.appendChild(rootElement);
            
            Element itemsElement = doc.createElement("items");
            rootElement.appendChild(itemsElement);
            
            // Add each shipment
            for (T item : data) {
                if (item instanceof Shipment) {
                    Shipment shipment = (Shipment) item;
                    Element shipmentElement = doc.createElement("shipment");
                    itemsElement.appendChild(shipmentElement);
                    
                    // Add basic fields
                    addElement(doc, shipmentElement, "shipmentID", shipment.getShipmentID());
                    addElement(doc, shipmentElement, "noResi", shipment.getNoResi());
                    addElement(doc, shipmentElement, "destAddress", shipment.getDestAddress());
                    addElement(doc, shipmentElement, "type", shipment.getType() != null ? shipment.getType().toString() : null);
                    addElement(doc, shipmentElement, "status", shipment.getStatus() != null ? shipment.getStatus().toString() : null);
                    addElement(doc, shipmentElement, "createdDate", shipment.getCreatedDate() != null ? shipment.getCreatedDate().toString() : null);
                    addElement(doc, shipmentElement, "latestUpdatedDate", shipment.getLatestUpdatedDate() != null ? shipment.getLatestUpdatedDate().toString() : null);
                    addElement(doc, shipmentElement, "sender", shipment.getSender());
                    addElement(doc, shipmentElement, "senderTelephone", shipment.getSenderTelephone());
                    addElement(doc, shipmentElement, "receiver", shipment.getReceiver());
                    addElement(doc, shipmentElement, "receiverTelephone", shipment.getReceiverTelephone());
                    addElement(doc, shipmentElement, "assignedCourierId", shipment.getAssignedCourierId());
                    
                    // Add concrete type
                    addElement(doc, shipmentElement, "shipmentConcreteType", shipment.getShipmentConcreteType());
                    
                    // Add parcels
                    if (shipment.getItemList() != null && !shipment.getItemList().isEmpty()) {
                        Element parcelsElement = doc.createElement("itemList");
                        shipmentElement.appendChild(parcelsElement);
                        
                        for (Parcel parcel : shipment.getItemList()) {
                            Element parcelElement = createParcelElement(doc, parcel);
                            parcelsElement.appendChild(parcelElement);
                        }
                    }
                    
                    // Add logs
                    if (shipment.getLog() != null && !shipment.getLog().isEmpty()) {
                        Element logsElement = doc.createElement("log");
                        shipmentElement.appendChild(logsElement);
                        
                        for (ShipmentLog log : shipment.getLog()) {
                            Element logElement = createShipmentLogElement(doc, log);
                            logsElement.appendChild(logElement);
                        }
                    }
                    
                    // Add subclass-specific fields
                    if (shipment instanceof InternationalShipment) {
                        InternationalShipment international = (InternationalShipment) shipment;
                        if (international.getCustomsData() != null) {
                            Element customsElement = createCustomsDataElement(doc, international.getCustomsData());
                            shipmentElement.appendChild(customsElement);
                        }
                    }
                }
            }
            
            // Write to file
            TransformerFactory transformerFactory = TransformerFactory.newInstance();
            Transformer transformer = transformerFactory.newTransformer();
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");
            transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "4");
            
            DOMSource source = new DOMSource(doc);
            StreamResult result = new StreamResult(new File(filePath));
            transformer.transform(source, result);
            
        } catch (Exception e) {
            System.err.println("Error saving shipments directly: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private Element createParcelElement(Document doc, Parcel parcel) {
        Element parcelElement = doc.createElement("parcel");
        
        addElement(doc, parcelElement, "ID", parcel.getID());
        addElement(doc, parcelElement, "description", parcel.getDescription());
        addElement(doc, parcelElement, "weight", String.valueOf(parcel.getWeight()));
        
        if (parcel.getDimension() != null) {
            Element dimensionElement = createDimensionElement(doc, parcel.getDimension());
            parcelElement.appendChild(dimensionElement);
        }
        
        return parcelElement;
    }

    private Element createShipmentLogElement(Document doc, ShipmentLog log) {
        Element logElement = doc.createElement("shipmentLog");
        
        addElement(doc, logElement, "timestamp", log.getTimestamp() != null ? log.getTimestamp().toString() : null);
        addElement(doc, logElement, "status", log.getStatus() != null ? log.getStatus().toString() : null);
        addElement(doc, logElement, "message", log.getMessage());
        
        return logElement;
    }

    private Element createCustomsDataElement(Document doc, CustomsData customs) {
        Element customsElement = doc.createElement("customsData");
        
        addElement(doc, customsElement, "taxCode", customs.getTaxCode());
        addElement(doc, customsElement, "taxDocPath", customs.getTaxDocPath());
        
        return customsElement;
    }

    private Element createDimensionElement(Document doc, Dimension dimension) {
        Element dimensionElement = doc.createElement("dimension");
        
        addElement(doc, dimensionElement, "length", String.valueOf(dimension.getP()));
        addElement(doc, dimensionElement, "width", String.valueOf(dimension.getL()));
        addElement(doc, dimensionElement, "height", String.valueOf(dimension.getT()));
        
        return dimensionElement;
    }

    private void addElement(Document doc, Element parent, String name, String value) {
        if (value != null) {
            Element element = doc.createElement(name);
            element.setTextContent(value);
            parent.appendChild(element);
        }
    }
}