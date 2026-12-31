package gnms;

import java.util.ArrayList;
import java.util.List;

/** Database tables with their columns and the labels shown on screen. '#' marks numeric columns. */
enum Entity {
    CITIZENS("citizens", "Citizen", "citizen_id#=Citizen ID", "nic=NIC", "fullname=Full Name", "address=Address",
            "phone=Phone", "email=Email", "dob=Date of Birth", "gender=Gender", "maritalstatus=Marital Status",
            "occupation=Occupation", "family_head_id#=Family Head ID", "create_by#=Created By",
            "create_date=Created Date"),
    FAMILIES("families", "Family", "family_id#=Family ID", "family_head_id#=Family Head ID", "address=Address",
            "total_members#=Total Members", "monthly_income#=Monthly Income"),
    CERTIFICATES("certificate", "Certificate", "certificate_id#=Certificate ID", "citizen_id#=Citizen ID",
            "certificate_type=Certificate Type", "issue_date=Issue Date", "purpose=Purpose",
            "certificate_number=Certificate Number", "validity_period=Validity Period", "status=Status"),
    WELFARE("welfare", "Welfare service", "service_id#=Service ID", "citizen_id#=Citizen ID",
            "service_type=Service Type", "amount#=Amount", "distribution_date=Distribution Date", "status=Status",
            "notes=Notes"),
    INCIDENTS("incidents", "Incident", "incident_id#=Incident ID", "incident_type=Incident Type",
            "incident_date=Incident Date", "location=Location", "description=Description",
            "complainant_id#=Complainant ID", "accused_id#=Accused ID", "status=Status"),
    PROPERTY("land_property", "Property", "property_id#=Property ID", "owner_id#=Owner ID",
            "property_type=Property Type", "address=Address", "extent=Extent", "deed_number=Deed Number",
            "registration_date=Registration Date", "current_value#=Current Value", "status=Status", "notes=Notes"),
    DISASTERS("disasters", "Disaster", "disaster_id#=Disaster ID", "disaster_type=Disaster Type",
            "occurrence_date=Occurrence Date", "location=Location", "severity=Severity",
            "affected_families#=Affected Families", "damage_estimate#=Damage Estimate",
            "relief_provided=Relief Provided", "status=Status", "created_by#=Created By",
            "created_date=Created Date"),
    COMMUNITY("community_activities", "Activity", "activity_id#=Activity ID", "activity_name=Activity Name",
            "activity_type=Activity Type", "organizer=Organizer", "activity_date=Activity Date",
            "location=Location", "participants_count#=Participants Count", "description=Description",
            "outcomes=Outcomes", "status=Status", "created_by#=Created By", "created_date=Created Date"),
    VOTERS("voter", "Voter", "voter_id#=Voter ID", "citizen_nic=Citizen NIC",
            "electoral_district=Electoral District", "registration_date=Registration Date", "status=Status"),
    USERS("users", "User", "user_id#=User ID", "username=Username", "fullname=Full Name", "email=Email",
            "role=Role"),
    GN("gn", "GN", "gn_id#=GN ID", "gn_code=GN Code", "gn_name=GN Name", "district=District",
            "created_by#=Created By", "created_date=Created Date", "user_id#=User ID"),
    CLERKS("clerk", "Clerk", "clerk_id#=Clerk ID", "clerk_name=Clerk Name", "user_id#=User ID",
            "assigned_gn_id#=Assigned GN ID", "created_by#=Created By", "created_date=Created Date");

    record Column(String name, String label, boolean numeric) {
    }

    final String table;
    final String title;
    final List<Column> columns;

    Entity(String table, String title, String... specs) {
        this.table = table;
        this.title = title;
        List<Column> parsed = new ArrayList<>();
        for (String spec : specs) {
            String[] parts = spec.split("=", 2);
            boolean numeric = parts[0].endsWith("#");
            parsed.add(new Column(parts[0].replace("#", ""), parts[1], numeric));
        }
        this.columns = List.copyOf(parsed);
    }

    /** The first column is always the primary key. */
    String key() {
        return columns.get(0).name();
    }

    String label(String column) {
        return columns.stream().filter(c -> c.name().equals(column)).map(Column::label).findFirst().orElse(column);
    }

    /** SELECT that names every column, so hidden ones such as users.password are never read. */
    String select() {
        return "SELECT " + String.join(", ", columns.stream().map(Column::name).toList()) + " FROM " + table;
    }
}
