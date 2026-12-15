package qlvb.kyso;

import java.io.IOException;
import java.io.InputStream;
import java.security.MessageDigest;
import java.security.cert.CertificateEncodingException;
import java.security.cert.X509Certificate;
import java.util.Arrays;
import org.bouncycastle.asn1.ASN1EncodableVector;
import org.bouncycastle.asn1.DERSet;
import org.bouncycastle.asn1.cms.Attribute;
import org.bouncycastle.asn1.cms.AttributeTable;
import org.bouncycastle.asn1.ess.ESSCertIDv2;
import org.bouncycastle.asn1.ess.SigningCertificateV2;
import org.bouncycastle.asn1.nist.NISTObjectIdentifiers;
import org.bouncycastle.asn1.pkcs.PKCSObjectIdentifiers;
import org.bouncycastle.asn1.x509.AlgorithmIdentifier;
import org.bouncycastle.cert.jcajce.JcaCertStore;
import org.bouncycastle.cms.CMSException;
import org.bouncycastle.cms.CMSSignedDataGenerator;
import org.bouncycastle.cms.CMSTypedData;
import org.bouncycastle.cms.DefaultSignedAttributeTableGenerator;
import org.bouncycastle.cms.jcajce.JcaSignerInfoGeneratorBuilder;
import org.bouncycastle.operator.ContentSigner;
import org.bouncycastle.operator.OperatorCreationException;
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder;
import org.bouncycastle.operator.jcajce.JcaDigestCalculatorProviderBuilder;

/**
 * Tạo chữ ký CMS tách rời (PAdES baseline B): ký SHA-256 với RSA bằng khóa trong tệp .p12,
 * kèm thuộc tính signing-certificate-v2 trỏ tới chứng thư người ký.
 */
public class P12KySoProvider implements KySoProvider {

    private final KhoaKy khoaKy;

    public P12KySoProvider(KhoaKy khoaKy) {
        this.khoaKy = khoaKy;
    }

    @Override
    public byte[] taoChuKyCms(InputStream noiDungCanKy) throws IOException {
        try {
            X509Certificate chungThu = khoaKy.chungThu();
            ContentSigner contentSigner = new JcaContentSignerBuilder("SHA256withRSA").build(khoaKy.khoaBiMat());
            CMSSignedDataGenerator gen = new CMSSignedDataGenerator();
            gen.addSignerInfoGenerator(
                new JcaSignerInfoGeneratorBuilder(new JcaDigestCalculatorProviderBuilder().build())
                    .setSignedAttributeGenerator(new DefaultSignedAttributeTableGenerator(thuocTinhChungThu(chungThu)))
                    .build(contentSigner, chungThu)
            );
            gen.addCertificates(new JcaCertStore(Arrays.asList(khoaKy.chuoiChungThu())));
            CMSTypedData duLieu = new DuLieuCanKy(noiDungCanKy.readAllBytes());
            return gen.generate(duLieu, false).getEncoded();
        } catch (OperatorCreationException | CMSException | CertificateEncodingException e) {
            throw new IOException("Không tạo được chữ ký số", e);
        }
    }

    private static AttributeTable thuocTinhChungThu(X509Certificate chungThu) throws CertificateEncodingException {
        try {
            byte[] bam = MessageDigest.getInstance("SHA-256").digest(chungThu.getEncoded());
            ESSCertIDv2 certId = new ESSCertIDv2(new AlgorithmIdentifier(NISTObjectIdentifiers.id_sha256), bam);
            ASN1EncodableVector v = new ASN1EncodableVector();
            v.add(new Attribute(PKCSObjectIdentifiers.id_aa_signingCertificateV2, new DERSet(new SigningCertificateV2(certId))));
            return new AttributeTable(v);
        } catch (java.security.NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    private record DuLieuCanKy(byte[] noiDung) implements CMSTypedData {
        @Override
        public org.bouncycastle.asn1.ASN1ObjectIdentifier getContentType() {
            return PKCSObjectIdentifiers.data;
        }

        @Override
        public void write(java.io.OutputStream out) throws IOException {
            out.write(noiDung);
        }

        @Override
        public Object getContent() {
            return noiDung;
        }
    }
}
