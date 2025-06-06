package com.owca.logistics.datastore;

import com.owca.logistics.model.Dimension;
import jakarta.xml.bind.annotation.adapters.XmlAdapter;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

public class DimensionAdapter extends XmlAdapter<Object, Dimension> {

    @Override
    public Dimension unmarshal(Object v) throws Exception {
        if (!(v instanceof Element)) return null;
        
        Element el = (Element) v;
        
        float p = getFloatValue(el, "p", 0);
        float l = getFloatValue(el, "l", 0);
        float t = getFloatValue(el, "t", 0);
        String unit = getTextContent(el, "unit");
        
        if (unit == null || unit.isEmpty()) {
            unit = "cm";
        }
        
        return new Dimension(p, l, t, unit);
    }
    
    private float getFloatValue(Element el, String name, float defaultVal) {
        String value = getTextContent(el, name);
        if (value != null && !value.isEmpty()) {
            try {
                return Float.parseFloat(value);
            } catch (NumberFormatException e) {
                return defaultVal;
            }
        }
        return defaultVal;
    }
    
    private String getTextContent(Element el, String name) {
        NodeList nodes = el.getElementsByTagName(name);
        if (nodes.getLength() > 0) {
            return nodes.item(0).getTextContent();
        }
        return null;
    }

    @Override
    public Element marshal(Dimension v) throws Exception {
        DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
        DocumentBuilder db = dbf.newDocumentBuilder();
        org.w3c.dom.Document doc = db.newDocument();
        
        Element element = doc.createElement("dimension");
        
        Element pElement = doc.createElement("p");
        pElement.setTextContent(String.valueOf(v.getP()));
        element.appendChild(pElement);
        
        Element lElement = doc.createElement("l");
        lElement.setTextContent(String.valueOf(v.getL()));
        element.appendChild(lElement);
        
        Element tElement = doc.createElement("t");
        tElement.setTextContent(String.valueOf(v.getT()));
        element.appendChild(tElement);
        
        Element unitElement = doc.createElement("unit");
        unitElement.setTextContent(v.getUnit());
        element.appendChild(unitElement);
        
        return element;
    }
}