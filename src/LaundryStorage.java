import java.util.ArrayList;

/**
 * STEP 2: THE STORAGE
 * 
 * Since we removed the complicated database, we need a place to store 
 * the records while the application is running.
 * 
 * We will use an ArrayList. Think of it as a dynamic array (a digital filing cabinet) 
 * where we can just toss our filled-out 'LaundryRecord' paper forms into!
 */
public class LaundryStorage {
    
    // This is our filing cabinet. It holds a list of LaundryRecord objects.
    // It is 'static' so that the whole program shares this ONE single filing cabinet.
    private static ArrayList<LaundryRecord> allRecords = new ArrayList<>();

    /**
     * This method adds a newly filled-out form into our filing cabinet.
     */
    public static void saveRecord(LaundryRecord record) {
        allRecords.add(record);
        System.out.println("Saved bag number: " + record.getBagNumber());
    }

    /**
     * This method searches the filing cabinet for a specific bag number.
     * It looks at every bag one by one. If it finds a match, it returns it.
     * If it finishes looking and finds nothing, it returns `null` (nothing).
     */
    public static LaundryRecord findByBagNumber(String searchBagNumber) {
        // A simple 'for each' loop: "For every 'record' inside 'allRecords'..."
        for (LaundryRecord record : allRecords) {
            
            // Check if the bag number matches the one we are searching for
            if (record.getBagNumber().equals(searchBagNumber)) {
                return record; // Match found! Hand it back.
            }
            
        }
        return null; // The loop finished and found nothing.
    }
}
