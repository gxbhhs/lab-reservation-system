package Model;

public class Lab {
    private int labId;
    private String labName;
    private String labCode;
    private int typeId;
    private int deptId;
    private int capacity;
    private String equipment;
    private int status; // 0-可用, 1-维修中, 2-停用
    private String location;
    private String typeName; // 扩展字段，用于显示
    private String deptName; // 扩展字段，用于显示

    public Lab() {}

    public Lab(int labId, String labName, String labCode, int typeId, int deptId,
               int capacity, String equipment, int status, String location) {
        this.labId = labId;
        this.labName = labName;
        this.labCode = labCode;
        this.typeId = typeId;
        this.deptId = deptId;
        this.capacity = capacity;
        this.equipment = equipment;
        this.status = status;
        this.location = location;
    }

    // Getter和Setter方法
    public int getLabId() {
        return labId;
    }

    public void setLabId(int labId) {
        this.labId = labId;
    }

    public String getLabName() {
        return labName;
    }

    public void setLabName(String labName) {
        this.labName = labName;
    }

    public String getLabCode() {
        return labCode;
    }

    public void setLabCode(String labCode) {
        this.labCode = labCode;
    }

    public int getTypeId() {
        return typeId;
    }

    public void setTypeId(int typeId) {
        this.typeId = typeId;
    }

    public int getDeptId() {
        return deptId;
    }

    public void setDeptId(int deptId) {
        this.deptId = deptId;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public String getEquipment() {
        return equipment;
    }

    public void setEquipment(String equipment) {
        this.equipment = equipment;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getTypeName() {
        return typeName;
    }

    public void setTypeName(String typeName) {
        this.typeName = typeName;
    }

    public String getDeptName() {
        return deptName;
    }

    public void setDeptName(String deptName) {
        this.deptName = deptName;
    }
}