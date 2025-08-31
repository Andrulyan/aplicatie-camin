package com.proiect.camin_backend.imports.schema;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;

/**
 * Catalog containing all available import schemas.
 * This class provides the complete schema information for all import types.
 */
@Component
@RequiredArgsConstructor
public class ImportSchemasCatalog {

    /**
     * Returns all available import schemas based on the discovery analysis.
     * 
     * @return List of ImportSchemaSpec objects
     */
    public List<ImportSchemaSpec> getAllSchemas() {
        return Arrays.asList(
            createStudentsSchema(),
            createRoomsSchema(),
            createPreferencesSchema(),
            createRequestsSchema(),
            createPricingSchema()
        );
    }

    private ImportSchemaSpec createStudentsSchema() {
        return ImportSchemaSpec.builder()
                .importType("students")
                .description("Import students/users with extended profile information")
                .requiredColumns(Arrays.asList("email"))
                .optionalColumns(Arrays.asList(
                    ImportSchemaSpec.OptionalColumn.builder()
                            .columnName("fullName")
                            .defaultValue("")
                            .description("Student's full name")
                            .dataType("String")
                            .build(),
                    ImportSchemaSpec.OptionalColumn.builder()
                            .columnName("faculty")
                            .defaultValue("ACS")
                            .description("Faculty name")
                            .dataType("String")
                            .build(),
                    ImportSchemaSpec.OptionalColumn.builder()
                            .columnName("field")
                            .defaultValue("IS")
                            .description("Field of study")
                            .dataType("String")
                            .build(),
                    ImportSchemaSpec.OptionalColumn.builder()
                            .columnName("studyLevel")
                            .defaultValue("L")
                            .description("Study level (L=Licenta, M=Master, D=Doctorat)")
                            .dataType("String")
                            .build(),
                    ImportSchemaSpec.OptionalColumn.builder()
                            .columnName("year")
                            .defaultValue("1")
                            .description("Study year")
                            .dataType("Integer")
                            .build(),
                    ImportSchemaSpec.OptionalColumn.builder()
                            .columnName("fundingType")
                            .defaultValue("BUDGET")
                            .description("Funding type")
                            .dataType("String")
                            .build(),
                    ImportSchemaSpec.OptionalColumn.builder()
                            .columnName("role")
                            .defaultValue("STUDENT")
                            .description("User role")
                            .dataType("String")
                            .build(),
                    ImportSchemaSpec.OptionalColumn.builder()
                            .columnName("password")
                            .defaultValue("Start123!")
                            .description("User password")
                            .dataType("String")
                            .build(),
                    ImportSchemaSpec.OptionalColumn.builder()
                            .columnName("gender")
                            .defaultValue("M")
                            .description("Gender")
                            .dataType("String")
                            .build(),
                    ImportSchemaSpec.OptionalColumn.builder()
                            .columnName("exemption")
                            .defaultValue("none")
                            .description("Exemption type")
                            .dataType("String")
                            .build(),
                    ImportSchemaSpec.OptionalColumn.builder()
                            .columnName("exemption_pct")
                            .defaultValue("0")
                            .description("Exemption percentage")
                            .dataType("Integer")
                            .build()
                ))
                .aliases(Arrays.asList(
                    ImportSchemaSpec.ColumnAlias.builder()
                            .primaryName("gender")
                            .alternativeNames(Arrays.asList("M", "MALE", "MASCULIN", "F", "FEMALE", "FEMININ"))
                            .description("Gender with multiple accepted values")
                            .build(),
                    ImportSchemaSpec.ColumnAlias.builder()
                            .primaryName("fundingType")
                            .alternativeNames(Arrays.asList("BUDGET", "B", "TAXA", "T"))
                            .description("Funding type with short forms")
                            .build(),
                    ImportSchemaSpec.ColumnAlias.builder()
                            .primaryName("exemption")
                            .alternativeNames(Arrays.asList("none", "niciuna", "orfan1", "orfan_1", "orfan2", "orfan_2", "cadru_didactic", "cadru", "profesor", "social", "sociala"))
                            .description("Exemption types with multiple language support")
                            .build()
                ))
                .exampleHeader("email,fullName,faculty,field,studyLevel,year,fundingType,role,password,gender,exemption,exemption_pct")
                .build();
    }

    private ImportSchemaSpec createRoomsSchema() {
        return ImportSchemaSpec.builder()
                .importType("rooms")
                .description("Import rooms with dormitory information")
                .requiredColumns(Arrays.asList("dormName", "roomNumber", "type", "capacity", "roomGenderPolicy", "monthlyRent"))
                .optionalColumns(Arrays.asList(
                    ImportSchemaSpec.OptionalColumn.builder()
                            .columnName("address")
                            .defaultValue("")
                            .description("Dormitory address")
                            .dataType("String")
                            .build(),
                    ImportSchemaSpec.OptionalColumn.builder()
                            .columnName("floor")
                            .defaultValue("")
                            .description("Floor number")
                            .dataType("Integer")
                            .build(),
                    ImportSchemaSpec.OptionalColumn.builder()
                            .columnName("active")
                            .defaultValue("true")
                            .description("Room active status")
                            .dataType("Boolean")
                            .build(),
                    ImportSchemaSpec.OptionalColumn.builder()
                            .columnName("hasBathroom")
                            .defaultValue("false")
                            .description("Has bathroom")
                            .dataType("Boolean")
                            .build(),
                    ImportSchemaSpec.OptionalColumn.builder()
                            .columnName("hasKitchen")
                            .defaultValue("false")
                            .description("Has kitchen")
                            .dataType("Boolean")
                            .build()
                ))
                .aliases(Arrays.asList())
                .exampleHeader("dormName,roomNumber,type,capacity,roomGenderPolicy,monthlyRent,address,floor,active,hasBathroom,hasKitchen")
                .build();
    }

    private ImportSchemaSpec createPreferencesSchema() {
        return ImportSchemaSpec.builder()
                .importType("preferences")
                .description("Import student preference profiles")
                .requiredColumns(Arrays.asList("email"))
                .optionalColumns(Arrays.asList(
                    ImportSchemaSpec.OptionalColumn.builder()
                            .columnName("cleanliness")
                            .defaultValue("5")
                            .description("Cleanliness preference (1-10)")
                            .dataType("Integer")
                            .build(),
                    ImportSchemaSpec.OptionalColumn.builder()
                            .columnName("quiet_hours")
                            .defaultValue("5")
                            .description("Quiet hours preference (1-10)")
                            .dataType("Integer")
                            .build(),
                    ImportSchemaSpec.OptionalColumn.builder()
                            .columnName("smoker")
                            .defaultValue("false")
                            .description("Smoking preference")
                            .dataType("Boolean")
                            .build(),
                    ImportSchemaSpec.OptionalColumn.builder()
                            .columnName("ac_usage")
                            .defaultValue("5")
                            .description("AC usage preference (1-10)")
                            .dataType("Integer")
                            .build(),
                    ImportSchemaSpec.OptionalColumn.builder()
                            .columnName("sociability")
                            .defaultValue("5")
                            .description("Sociability preference (1-10)")
                            .dataType("Integer")
                            .build(),
                    ImportSchemaSpec.OptionalColumn.builder()
                            .columnName("bedtime")
                            .defaultValue("5")
                            .description("Bedtime preference (1-10)")
                            .dataType("Integer")
                            .build(),
                    ImportSchemaSpec.OptionalColumn.builder()
                            .columnName("w_cleanliness")
                            .defaultValue("5")
                            .description("Cleanliness weight (1-10)")
                            .dataType("Integer")
                            .build(),
                    ImportSchemaSpec.OptionalColumn.builder()
                            .columnName("w_quiet_hours")
                            .defaultValue("5")
                            .description("Quiet hours weight (1-10)")
                            .dataType("Integer")
                            .build(),
                    ImportSchemaSpec.OptionalColumn.builder()
                            .columnName("w_smoker")
                            .defaultValue("5")
                            .description("Smoking weight (1-10)")
                            .dataType("Integer")
                            .build(),
                    ImportSchemaSpec.OptionalColumn.builder()
                            .columnName("w_ac_usage")
                            .defaultValue("5")
                            .description("AC usage weight (1-10)")
                            .dataType("Integer")
                            .build(),
                    ImportSchemaSpec.OptionalColumn.builder()
                            .columnName("w_sociability")
                            .defaultValue("5")
                            .description("Sociability weight (1-10)")
                            .dataType("Integer")
                            .build(),
                    ImportSchemaSpec.OptionalColumn.builder()
                            .columnName("w_bedtime")
                            .defaultValue("5")
                            .description("Bedtime weight (1-10)")
                            .dataType("Integer")
                            .build()
                ))
                .aliases(Arrays.asList(
                    ImportSchemaSpec.ColumnAlias.builder()
                            .primaryName("smoker")
                            .alternativeNames(Arrays.asList("true", "1", "yes", "da", "false", "0", "no", "nu"))
                            .description("Boolean values with multiple formats")
                            .build()
                ))
                .exampleHeader("email,cleanliness,quiet_hours,smoker,ac_usage,sociability,bedtime,w_cleanliness,w_quiet_hours,w_smoker,w_ac_usage,w_sociability,w_bedtime")
                .build();
    }

    private ImportSchemaSpec createRequestsSchema() {
        return ImportSchemaSpec.builder()
                .importType("requests")
                .description("Import housing requests with priority fields")
                .requiredColumns(Arrays.asList("email"))
                .optionalColumns(Arrays.asList(
                    ImportSchemaSpec.OptionalColumn.builder()
                            .columnName("dormPref1")
                            .defaultValue("")
                            .description("First dorm preference")
                            .dataType("String")
                            .build(),
                    ImportSchemaSpec.OptionalColumn.builder()
                            .columnName("dormPref2")
                            .defaultValue("")
                            .description("Second dorm preference")
                            .dataType("String")
                            .build(),
                    ImportSchemaSpec.OptionalColumn.builder()
                            .columnName("dormPref3")
                            .defaultValue("")
                            .description("Third dorm preference")
                            .dataType("String")
                            .build(),
                    ImportSchemaSpec.OptionalColumn.builder()
                            .columnName("roomSizePref")
                            .defaultValue("")
                            .description("Room size preference")
                            .dataType("Integer")
                            .build(),
                    ImportSchemaSpec.OptionalColumn.builder()
                            .columnName("medicalNote")
                            .defaultValue("")
                            .description("Medical notes")
                            .dataType("String")
                            .build(),
                    ImportSchemaSpec.OptionalColumn.builder()
                            .columnName("status")
                            .defaultValue("SUBMITTED")
                            .description("Request status")
                            .dataType("String")
                            .build(),
                    ImportSchemaSpec.OptionalColumn.builder()
                            .columnName("backlogs")
                            .defaultValue("0")
                            .description("Number of backlogs")
                            .dataType("Integer")
                            .build(),
                    ImportSchemaSpec.OptionalColumn.builder()
                            .columnName("continuity")
                            .defaultValue("false")
                            .description("Continuity preference")
                            .dataType("Boolean")
                            .build(),
                    ImportSchemaSpec.OptionalColumn.builder()
                            .columnName("medicalPriority")
                            .defaultValue("false")
                            .description("Medical priority")
                            .dataType("Boolean")
                            .build(),
                    ImportSchemaSpec.OptionalColumn.builder()
                            .columnName("created_at")
                            .defaultValue("")
                            .description("Creation timestamp")
                            .dataType("DateTime")
                            .build()
                ))
                .aliases(Arrays.asList())
                .exampleHeader("email,dormPref1,dormPref2,dormPref3,roomSizePref,medicalNote,status,backlogs,continuity,medicalPriority,created_at")
                .build();
    }

    private ImportSchemaSpec createPricingSchema() {
        return ImportSchemaSpec.builder()
                .importType("pricing")
                .description("Import pricing policies for different funding types")
                .requiredColumns(Arrays.asList("fundingType", "basePrice"))
                .optionalColumns(Arrays.asList())
                .aliases(Arrays.asList(
                    ImportSchemaSpec.ColumnAlias.builder()
                            .primaryName("fundingType")
                            .alternativeNames(Arrays.asList("BUDGET", "B", "TAXA", "T"))
                            .description("Funding type with short forms")
                            .build()
                ))
                .exampleHeader("fundingType,basePrice")
                .build();
    }
}
