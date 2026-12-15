package qlvb.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;

/**
 * Phiên bản tệp lưu lại trước mỗi lần ký
 */
@Entity
@Table(name = "phien_ban_tep")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class PhienBanTep implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Column(name = "phien_ban", nullable = false)
    private Integer phienBan;

    @NotNull
    @Size(max = 500)
    @Column(name = "duong_dan", length = 500, nullable = false)
    private String duongDan;

    @Size(max = 64)
    @Column(name = "ma_bam", length = 64)
    private String maBam;

    @Column(name = "tao_luc")
    private Instant taoLuc;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "vanBan" }, allowSetters = true)
    private TepVanBan tepVanBan;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "user", "donVi", "chucVu" }, allowSetters = true)
    private NguoiDung nguoiTao;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public PhienBanTep id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getPhienBan() {
        return this.phienBan;
    }

    public PhienBanTep phienBan(Integer phienBan) {
        this.setPhienBan(phienBan);
        return this;
    }

    public void setPhienBan(Integer phienBan) {
        this.phienBan = phienBan;
    }

    public String getDuongDan() {
        return this.duongDan;
    }

    public PhienBanTep duongDan(String duongDan) {
        this.setDuongDan(duongDan);
        return this;
    }

    public void setDuongDan(String duongDan) {
        this.duongDan = duongDan;
    }

    public String getMaBam() {
        return this.maBam;
    }

    public PhienBanTep maBam(String maBam) {
        this.setMaBam(maBam);
        return this;
    }

    public void setMaBam(String maBam) {
        this.maBam = maBam;
    }

    public Instant getTaoLuc() {
        return this.taoLuc;
    }

    public PhienBanTep taoLuc(Instant taoLuc) {
        this.setTaoLuc(taoLuc);
        return this;
    }

    public void setTaoLuc(Instant taoLuc) {
        this.taoLuc = taoLuc;
    }

    public TepVanBan getTepVanBan() {
        return this.tepVanBan;
    }

    public void setTepVanBan(TepVanBan tepVanBan) {
        this.tepVanBan = tepVanBan;
    }

    public PhienBanTep tepVanBan(TepVanBan tepVanBan) {
        this.setTepVanBan(tepVanBan);
        return this;
    }

    public NguoiDung getNguoiTao() {
        return this.nguoiTao;
    }

    public void setNguoiTao(NguoiDung nguoiDung) {
        this.nguoiTao = nguoiDung;
    }

    public PhienBanTep nguoiTao(NguoiDung nguoiDung) {
        this.setNguoiTao(nguoiDung);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof PhienBanTep)) {
            return false;
        }
        return getId() != null && getId().equals(((PhienBanTep) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "PhienBanTep{" +
            "id=" + getId() +
            ", phienBan=" + getPhienBan() +
            ", duongDan='" + getDuongDan() + "'" +
            ", maBam='" + getMaBam() + "'" +
            ", taoLuc='" + getTaoLuc() + "'" +
            "}";
    }
}
