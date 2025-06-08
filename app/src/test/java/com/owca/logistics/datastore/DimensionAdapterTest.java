package com.owca.logistics.datastore;

import com.owca.logistics.model.Dimension;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import javax.xml.parsers.DocumentBuilderFactory;

import static org.junit.jupiter.api.Assertions.*;

public class DimensionAdapterTest {

    @Test
    void testUnmarshal_validElement() throws Exception {
        Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
        Element dimEl = doc.createElement("dimension");

        Element p = doc.createElement("p");
        p.setTextContent("10.5");
        dimEl.appendChild(p);

        Element l = doc.createElement("l");
        l.setTextContent("20.0");
        dimEl.appendChild(l);

        Element t = doc.createElement("t");
        t.setTextContent("5.5");
        dimEl.appendChild(t);

        Element unit = doc.createElement("unit");
        unit.setTextContent("cm");
        dimEl.appendChild(unit);

        DimensionAdapter adapter = new DimensionAdapter();
        Dimension dim = adapter.unmarshal(dimEl);

        assertNotNull(dim);
        assertEquals(10.5f, dim.getP());
        assertEquals(20.0f, dim.getL());
        assertEquals(5.5f, dim.getT());
        assertEquals("cm", dim.getUnit());
    }

    @Test
    void testUnmarshal_missingUnit() throws Exception {
        Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
        Element dimEl = doc.createElement("dimension");

        Element p = doc.createElement("p");
        p.setTextContent("1");
        dimEl.appendChild(p);

        Element l = doc.createElement("l");
        l.setTextContent("2");
        dimEl.appendChild(l);

        Element t = doc.createElement("t");
        t.setTextContent("3");
        dimEl.appendChild(t);

        // No unit element

        DimensionAdapter adapter = new DimensionAdapter();
        Dimension dim = adapter.unmarshal(dimEl);

        assertNotNull(dim);
        assertEquals("cm", dim.getUnit()); // default
    }

    @Test
    void testUnmarshal_invalidFloat() throws Exception {
        Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
        Element dimEl = doc.createElement("dimension");

        Element p = doc.createElement("p");
        p.setTextContent("abc"); // invalid
        dimEl.appendChild(p);

        Element l = doc.createElement("l");
        l.setTextContent(""); // empty
        dimEl.appendChild(l);

        Element t = doc.createElement("t");
        t.setTextContent("3.5");
        dimEl.appendChild(t);

        Element unit = doc.createElement("unit");
        unit.setTextContent("mm");
        dimEl.appendChild(unit);

        DimensionAdapter adapter = new DimensionAdapter();
        Dimension dim = adapter.unmarshal(dimEl);

        assertNotNull(dim);
        assertEquals(0f, dim.getP()); // fallback default
        assertEquals(0f, dim.getL()); // fallback default
        assertEquals(3.5f, dim.getT());
        assertEquals("mm", dim.getUnit());
    }

    @Test
    void testUnmarshal_notElement() throws Exception {
        DimensionAdapter adapter = new DimensionAdapter();
        assertNull(adapter.unmarshal("not an element"));
    }

    @Test
    void testMarshal() throws Exception {
        Dimension dim = new Dimension(1.1f, 2.2f, 3.3f, "cm");
        DimensionAdapter adapter = new DimensionAdapter();
        Element el = adapter.marshal(dim);

        assertEquals("dimension", el.getTagName());
        assertEquals("1.1", el.getElementsByTagName("p").item(0).getTextContent());
        assertEquals("2.2", el.getElementsByTagName("l").item(0).getTextContent());
        assertEquals("3.3", el.getElementsByTagName("t").item(0).getTextContent());
        assertEquals("cm", el.getElementsByTagName("unit").item(0).getTextContent());
    }
}