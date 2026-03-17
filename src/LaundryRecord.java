/**
 * STEP 1: THE DATA MODEL
 * 
 * This class is like a totally blank form or a paper receipt template.
 * When a student comes to submit laundry, we create a "new LaundryRecord()"
 * and fill in the blanks using the methods below.
 */
public class LaundryRecord {

    // These are the "blanks" on our paper form.
    // We keep them 'private' so no one can mess with them directly.
    // They have to use our getter/setter methods to change them safely.
    private String enrollmentNumber;
    private String bagNumber;
    private String dropDate;
    private String pickupDate;

    // Clothes quantities
    private int shirt;
    private int pant;
    private int tshirt;
    private int towel;
    private int socks;
    private int undergarments;

    // Total count and status of the bag
    private int totalItems;
    private String status;

    // A simple method to calculate the total automatically!
    public void calculateTotal() {
        this.totalItems = shirt + pant + tshirt + towel + socks + undergarments;
    }

    // --- GETTERS AND SETTERS ---
    // These are just simple functions to Write (Set) or Read (Get) the values.
    // For example, setShirt(5) saves 5 into the shirt variable.
    // getShirt() returns the number 5.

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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
