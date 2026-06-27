public class Device {
    private String name;
    private String zone;
    private  int sensitivityLevel;
    private int vulnerabilityScore;
    Device(String name,String zone,int sensitivityLevel,int vulnerabilityScore){
        this.name=name;
        this.zone=zone;
        this.vulnerabilityScore=vulnerabilityScore;
        this.sensitivityLevel=sensitivityLevel;
    }
    void setName(String name){
        this.name=name;
    }
    void setZone(String zone){
        this.zone=zone;
    }
    void setSensitivityLevel(int sensitivityLevel){
        this.sensitivityLevel=sensitivityLevel;
    }
    void setVulnerabilityScore(int vulnerabilityScore){
        this.vulnerabilityScore=vulnerabilityScore;
    }
    String getName(){
        return  name;
    }
    String getZone(){
        return zone;
    }
    int getSensitivityLevel(){
        return sensitivityLevel;
    }
    int getVulnerabilityScore(){
        return vulnerabilityScore;
    }

    @Override
    public String toString() {
        return "zone : " + zone;
    }
}
