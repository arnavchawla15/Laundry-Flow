public class LaundryRecord {
    private String enrollmentNumber;
    private String bagNumber;
    private String dropDate;
    private String pickupDate;

    private int shirt;
    private int pant;
    private int tshirt;
    private int towel;
    private int socks;
    private int undergarments;

    private int totalItems;
    private String status;

    public void calculateTotal() {
        this.totalItems = shirt + pant + tshirt + towel + socks + undergarments;
    }

    public String getEnrollmentNumber() {
        return enrollmentNumber;
    }

    public void setEnrollmentNumber(String enrollmentNumber) {
        this.enrollmentNumber = enrollmentNumber;
    }

    public String getBagNumber() {
        return bagNumber;
    }

    public void setBagNumber(String bagNumber) {
        this.bagNumber = bagNumber;
    }

    public String getDropDate() {
        return dropDate;
    }

    public void setDropDate(String dropDate) {
        this.dropDate = dropDate;
    }

    public String getPickupDate() {
        return pickupDate;
    }

    public void setPickupDate(String pickupDate) {
        this.pickupDate = pickupDate;
    }

    public int getShirt() {
        return shirt;
    }

    public void setShirt(int shirt) {
        this.shirt = shirt;
    }

    public int getPant() {
        return pant;
    }

    public void setPant(int pant) {
        this.pant = pant;
    }

    public int getTshirt() {
        return tshirt;
    }

    public void setTshirt(int tshirt) {
        this.tshirt = tshirt;
    }

    public int getTowel() {
        return towel;
    }

    public void setTowel(int towel) {
        this.towel = towel;
    }

    public int getSocks() {
        return socks;
    }

    public void setSocks(int socks) {
        this.socks = socks;
    }

    public int getUndergarments() {
        return undergarments;
    }

    public void setUndergarments(int undergarments) {
        this.undergarments = undergarments;
    }

    public int getTotalItems() {
        return totalItems;
    }

    public void setTotalItems(int totalItems) {
        this.totalItems = totalItems;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
