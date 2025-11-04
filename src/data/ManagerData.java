package data;

public class ManagerData {
    public final int id;                    // maps to id in managers table
    public final String username;           // maps to username in managers
    public final String password;           // maps to password in managers
    public final String pharmacyName;       // maps to pharmacy_name in managers
    public final String drugLicenseNumber;  // maps to drug_license_number in managers
    public final String registrationId;     // maps to registration_id in managers
    public final String contactNumber;      // maps to contact_number in managers

    // If you need the pharmacyId as a foreign key reference (from the pharmacy table)
    public int pharmacyId;

    // Constructor
    public ManagerData(int id, String username, String password, String pharmacyName,
                       String drugLicenseNumber, String registrationId, String contactNumber) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.pharmacyName = pharmacyName;
        this.drugLicenseNumber = drugLicenseNumber;
        this.registrationId = registrationId;
        this.contactNumber = contactNumber;
    }
}
