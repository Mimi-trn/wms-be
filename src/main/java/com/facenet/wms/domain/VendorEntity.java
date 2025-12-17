package com.facenet.wms.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "vendor")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class VendorEntity extends AbstractAuditingEntity<Integer> {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "vendor_id", nullable = false)
    private Integer id;
    @Column(name = "vendor_code")
    private String vendorCode;
    @Column(name = "vendor_name")
    private String vendorName;
    @Column(name = "other_name")
    private String otherName;
    @Column(name = "tax_code")
    private String taxCode;
    @Column(name = "currency")
    private String currency;
    @Column(name = "phone")
    private String phone;
    @Column(name = "email")
    private String email;
    @Column(name = "fax_code")
    private String faxCode;
    @Column(name = "address")
    private String address;
    @Column(name = "contact_id")
    private String contactId;
    @Column(name = "contact_name")
    private String contactName;
    @Column(name = "contact_position")
    private String contactPosition;
    @Column(name = "contact_title")
    private String contactTitle;
    @Column(name = "contact_gender")
    private String contactGender;
    @Column(name = "contact_phone")
    private String contactPhone;
    @Column(name = "contact_email")
    private String contactEmail;
    @Column(name = "contact_address")
    private String contactAddress;
    @Column(name = "contact_nationality")
    private String contactNationality;
    @Column(name = "contact_birth_date")
    private LocalDate contactBirthDate;
    @Column(name = "status")
    private Integer status;
    @Column(name = "note")
    private String note;
    @Column(name = "is_active")
    private Boolean isActive = true;
}
