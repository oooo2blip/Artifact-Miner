package com.artifactminer.model;

public class EventConfig {
    
    private Double eventProbability;
    private Double collapseProb;
    private Double echoProb;
    private Double relicProb;
    private Double geodeProb;
    private Double fossilProb;
    private Double riftProb;

    public EventConfig() {
        this.eventProbability = 0.12;
        this.collapseProb = 0.30;
        this.echoProb = 0.25;
        this.relicProb = 0.10;
        this.geodeProb = 0.15;
        this.fossilProb = 0.15;
        this.riftProb = 0.05;
    }

    public Double getEventProbability() {
        return eventProbability;
    }

    public void setEventProbability(Double eventProbability) {
        this.eventProbability = eventProbability;
    }

    public Double getCollapseProb() {
        return collapseProb;
    }

    public void setCollapseProb(Double collapseProb) {
        this.collapseProb = collapseProb;
    }

    public Double getEchoProb() {
        return echoProb;
    }

    public void setEchoProb(Double echoProb) {
        this.echoProb = echoProb;
    }

    public Double getRelicProb() {
        return relicProb;
    }

    public void setRelicProb(Double relicProb) {
        this.relicProb = relicProb;
    }

    public Double getGeodeProb() {
        return geodeProb;
    }

    public void setGeodeProb(Double geodeProb) {
        this.geodeProb = geodeProb;
    }

    public Double getFossilProb() {
        return fossilProb;
    }

    public void setFossilProb(Double fossilProb) {
        this.fossilProb = fossilProb;
    }

    public Double getRiftProb() {
        return riftProb;
    }

    public void setRiftProb(Double riftProb) {
        this.riftProb = riftProb;
    }
}
