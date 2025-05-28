package com.owca.logistics.model;

import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement
public class CustomsInformation {
    final private String taxCode;
    final private String taxDocPath;

    public CustomsInformation(){
        taxCode = "Default";
        taxDocPath = null;
    }

    public CustomsInformation(String taxCode, String taxDocPath){
        this.taxCode = taxCode;
        this.taxDocPath = taxDocPath;
    }

    public String getTaxCode() { return taxCode; }
    public String getTaxDocPath() { return taxDocPath; }
}
