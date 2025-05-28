package com.owca.logistics.model;

import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement
public class Dimension {
  final private float p; // length
  final private float l; // width
  final private float t; // height
  final private String unit; 

  public Dimension(float p, float l, float t, String unit) {
    this.p = p;
    this.l = l;
    this.t = t;
    this.unit = unit;
  }

  public Dimension(float p, float l, float t) {
    this(p, l, t, "cm");
  }

  public float getP() { return p; }
  public float getL() { return l; }
  public float getT() { return t; }
  public String getUnit() { return unit; }
}