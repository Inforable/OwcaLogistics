package com.owca.logistics.model;

import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement
public class CustomsData {
    final private String taxCode;
    final private String taxDocPath;

    public CustomsData(){
        taxCode = "Default";
        taxDocPath = null;
    }

    public CustomsData(String taxCode, String taxDocPath){
        this.taxCode = taxCode;
        this.taxDocPath = taxDocPath;
    }

    public String getTaxCode() { return taxCode; }
    public String getTaxDocPath() { return taxDocPath; }
}
