package qlvb.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Properties specific to Qlvb.
 * <p>
 * Properties are configured in the {@code application.yml} file.
 * See {@link tech.jhipster.config.JHipsterProperties} for a good example.
 */
@ConfigurationProperties(prefix = "application", ignoreUnknownFields = false)
public class ApplicationProperties {

    private final Liquibase liquibase = new Liquibase();
    private final KySo kySo = new KySo();

    // jhipster-needle-application-properties-property

    public Liquibase getLiquibase() {
        return liquibase;
    }

    public KySo getKySo() {
        return kySo;
    }

    // jhipster-needle-application-properties-property-getter

    public static class Liquibase {

        private Boolean asyncStart = true;

        public Boolean getAsyncStart() {
            return asyncStart;
        }

        public void setAsyncStart(Boolean asyncStart) {
            this.asyncStart = asyncStart;
        }
    }

    /** Cấu hình module ký số: nơi lưu tệp văn bản, chứng thư thử nghiệm và font hiển thị chữ ký. */
    public static class KySo {

        private String thuMucLuuTru = "luu-tru";
        private String tepFont = "C:/Windows/Fonts/arial.ttf";
        private boolean taoDuLieuMau = false;

        public String getThuMucLuuTru() {
            return thuMucLuuTru;
        }

        public void setThuMucLuuTru(String thuMucLuuTru) {
            this.thuMucLuuTru = thuMucLuuTru;
        }

        public String getTepFont() {
            return tepFont;
        }

        public void setTepFont(String tepFont) {
            this.tepFont = tepFont;
        }

        public boolean isTaoDuLieuMau() {
            return taoDuLieuMau;
        }

        public void setTaoDuLieuMau(boolean taoDuLieuMau) {
            this.taoDuLieuMau = taoDuLieuMau;
        }
    }

    // jhipster-needle-application-properties-property-class
}
