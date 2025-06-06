package com.owca.logistics.datastore;

import java.util.ArrayList;
import java.util.List;
import jakarta.xml.bind.annotation.*;

import com.owca.logistics.model.*;

@XmlRootElement(name = "list-wrapper")
@XmlAccessorType(XmlAccessType.FIELD)
public class ListWrapper<T> {
    @XmlElementWrapper(name = "items")
    @XmlElements({        
        @XmlElement(name = "user", type = Admin.class),
        @XmlElement(name = "user", type = Courier.class),
        @XmlElement(name = "parcel", type = Parcel.class),
        @XmlElement(name = "dimension", type = Dimension.class),
        @XmlElement(name = "shipment", type = DomesticShipment.class),
        @XmlElement(name = "shipment", type = InternationalShipment.class),
      })
    private List<T> items;
    
    public ListWrapper() {
        items = new ArrayList<>();
    }
    
    public ListWrapper(List<T> items) {
        this.items = items;
    }
    
    public List<T> getItems() {
        return items;
    }
    
    public void setItems(List<T> items) {
        this.items = items;
    }
}
