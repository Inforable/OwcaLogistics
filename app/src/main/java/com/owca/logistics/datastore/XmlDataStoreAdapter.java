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
import com.owca.logistics.enums.UserRole;
import com.owca.logistics.enums.Gender;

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

    private void addElement(Document doc, Element parent, String name, String value) {
        if (value != null) {
            Element element = doc.createElement(name);
            element.setTextContent(value);
            parent.appendChild(element);
        }
    }
}