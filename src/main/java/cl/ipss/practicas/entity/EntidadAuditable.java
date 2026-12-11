package cl.ipss.practicas.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.Version;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class EntidadAuditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @CreatedDate
    @Column(name = "creado_en", nullable = false, updatable = false)
    private LocalDateTime creadoEn;

    @CreatedBy
    @Column(name = "creado_por", nullable = false, updatable = false, length = 80)
    private String creadoPor;

    @LastModifiedDate
    @Column(name = "modificado_en", nullable = false)
    private LocalDateTime modificadoEn;

    @LastModifiedBy
    @Column(name = "modificado_por", nullable = false, length = 80)
    private String modificadoPor;

    @Version
    @Column(nullable = false)
    private Long version;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public LocalDateTime getCreadoEn() { return creadoEn; }
    public String getCreadoPor() { return creadoPor; }
    public LocalDateTime getModificadoEn() { return modificadoEn; }
    public String getModificadoPor() { return modificadoPor; }
    public Long getVersion() { return version; }
    public void setVersion(Long version) { this.version = version; }
}
