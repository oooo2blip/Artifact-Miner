package com.artifactminer.model;

import jakarta.persistence.*;

@Entity
@Table(name = "combination_rules")
public class CombinationRule {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "rule_code", nullable = false, unique = true)
    private String ruleCode;
    
    @Column(name = "rule_name", nullable = false)
    private String ruleName;
    
    @Column(name = "description")
    private String description;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "input_artifact_1_id", nullable = false)
    private ArtifactDefinition inputArtifact1;
    
    @Column(name = "input_count_1", nullable = false)
    private Integer inputCount1 = 1;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "input_artifact_2_id")
    private ArtifactDefinition inputArtifact2;
    
    @Column(name = "input_count_2")
    private Integer inputCount2 = 0;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "input_artifact_3_id")
    private ArtifactDefinition inputArtifact3;
    
    @Column(name = "input_count_3")
    private Integer inputCount3 = 0;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "output_artifact_id", nullable = false)
    private ArtifactDefinition outputArtifact;
    
    @Column(name = "is_hidden", nullable = false)
    private Boolean isHidden = false;
    
    @Column(name = "discovery_requirement")
    private String discoveryRequirement;
    
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
    
    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder = 0;

    public CombinationRule() {
    }

    public CombinationRule(String ruleCode, String ruleName, 
                          ArtifactDefinition input1, Integer count1,
                          ArtifactDefinition output) {
        this.ruleCode = ruleCode;
        this.ruleName = ruleName;
        this.inputArtifact1 = input1;
        this.inputCount1 = count1;
        this.outputArtifact = output;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getRuleCode() {
        return ruleCode;
    }

    public void setRuleCode(String ruleCode) {
        this.ruleCode = ruleCode;
    }

    public String getRuleName() {
        return ruleName;
    }

    public void setRuleName(String ruleName) {
        this.ruleName = ruleName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public ArtifactDefinition getInputArtifact1() {
        return inputArtifact1;
    }

    public void setInputArtifact1(ArtifactDefinition inputArtifact1) {
        this.inputArtifact1 = inputArtifact1;
    }

    public Integer getInputCount1() {
        return inputCount1;
    }

    public void setInputCount1(Integer inputCount1) {
        this.inputCount1 = inputCount1;
    }

    public ArtifactDefinition getInputArtifact2() {
        return inputArtifact2;
    }

    public void setInputArtifact2(ArtifactDefinition inputArtifact2) {
        this.inputArtifact2 = inputArtifact2;
    }

    public Integer getInputCount2() {
        return inputCount2;
    }

    public void setInputCount2(Integer inputCount2) {
        this.inputCount2 = inputCount2;
    }

    public ArtifactDefinition getInputArtifact3() {
        return inputArtifact3;
    }

    public void setInputArtifact3(ArtifactDefinition inputArtifact3) {
        this.inputArtifact3 = inputArtifact3;
    }

    public Integer getInputCount3() {
        return inputCount3;
    }

    public void setInputCount3(Integer inputCount3) {
        this.inputCount3 = inputCount3;
    }

    public ArtifactDefinition getOutputArtifact() {
        return outputArtifact;
    }

    public void setOutputArtifact(ArtifactDefinition outputArtifact) {
        this.outputArtifact = outputArtifact;
    }

    public Boolean getIsHidden() {
        return isHidden;
    }

    public void setIsHidden(Boolean isHidden) {
        this.isHidden = isHidden;
    }

    public String getDiscoveryRequirement() {
        return discoveryRequirement;
    }

    public void setDiscoveryRequirement(String discoveryRequirement) {
        this.discoveryRequirement = discoveryRequirement;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public Integer getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public boolean hasSecondInput() {
        return inputArtifact2 != null && inputCount2 > 0;
    }

    public boolean hasThirdInput() {
        return inputArtifact3 != null && inputCount3 > 0;
    }

    public int getTotalInputArtifacts() {
        int count = 1;
        if (hasSecondInput()) count++;
        if (hasThirdInput()) count++;
        return count;
    }
}
