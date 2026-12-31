package com.github.zhkl0228.impersonator;

import okhttp3.Http2Connection;
import okhttp3.Settings;
import org.bouncycastle.tls.CertificateCompressionAlgorithm;
import org.bouncycastle.tls.ExtensionType;
import org.bouncycastle.tls.NamedGroup;
import org.bouncycastle.tls.PskKeyExchangeMode;
import org.bouncycastle.tls.SignatureAndHashAlgorithm;
import org.bouncycastle.tls.SignatureScheme;
import org.bouncycastle.tls.TlsExtensionsUtils;
import org.bouncycastle.tls.TlsUtils;

import java.io.IOException;
import java.util.Locale;
import java.util.Map;

/**
 * Firefox Android (GeckoView 162) profile calibrated from real Android device captures.
 */
class FirefoxAndroid extends ImpersonatorFactory {

    FirefoxAndroid() {
        super(
            "4865-4867-4866-49195-49199-52393-52392-49196-49200-49171-49172-156-157-47-53",
            "Mozilla/5.0 (Android 13; Mobile; rv:162.0) Gecko/162.0 Firefox/162.0",
            true // dukung ECH
        );
    }

    @Override
    public void fillRequestHeaders(Map<String, String> headers) {
        Locale locale = Locale.getDefault();
        boolean navigation = isNavigation(headers);

        putDefault(headers, "Accept",
            "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8");
        putDefault(headers, "Accept-Language",
            String.format("%s,%s;q=0.5",
                locale.toString().replace('_', '-'), locale.getLanguage()));
        putDefault(headers, "Accept-Encoding", "gzip, deflate, br, zstd");
        putNavigationDefault(headers, "Upgrade-Insecure-Requests", "1", navigation);
        putDefault(headers, "Sec-Fetch-Dest", "document");
        putDefault(headers, "Sec-Fetch-Mode", "navigate");
        putDefault(headers, "Sec-Fetch-Site", "none");
        putNavigationDefault(headers, "Sec-Fetch-User", "?1", navigation);
        putDefault(headers, "Priority", "u=0, i");
        putDefault(headers, "TE", "trailers");
    }

    @Override
    public void onHttp2ConnectionInit(Http2Connection http2Connection) {
        http2Connection.removeSetting(Settings.INITIAL_WINDOW_SIZE);
        http2Connection.setSetting(Settings.HEADER_TABLE_SIZE, 4096);
        http2Connection.setSetting(Settings.ENABLE_PUSH, 0);
        http2Connection.setSetting(Settings.INITIAL_WINDOW_SIZE, 32768);
        http2Connection.setSetting(Settings.MAX_FRAME_SIZE, 16384);
        http2Connection.setWindowSizeIncrement(12517377L);
        http2Connection.setHeaderOrder(getPseudoHeaderOrder());
    }

    @Override
    public String getPseudoHeaderOrder() {
        return "m,p,a,s";
    }

    @Override
    public int[] getKeyShareGroups() {
        return new int[] {
            NamedGroup.X25519MLKEM768,
            NamedGroup.x25519,
            NamedGroup.secp256r1,
            NamedGroup.secp384r1,
            NamedGroup.secp521r1
        };
    }

    @Override
    protected ExtensionOrder onSendClientHelloMessageInternal(Map<Integer, byte[]> clientExtensions)
            throws IOException {
        clientExtensions.put(ExtensionType.session_ticket, TlsUtils.EMPTY_BYTES);

        addSignatureAlgorithmsExtension(clientExtensions,
            SignatureAndHashAlgorithm.create(SignatureScheme.ecdsa_secp256r1_sha256),
            SignatureAndHashAlgorithm.create(SignatureScheme.ecdsa_secp384r1_sha384),
            SignatureAndHashAlgorithm.create(SignatureScheme.ecdsa_secp521r1_sha512),
            SignatureAndHashAlgorithm.rsa_pss_rsae_sha256,
            SignatureAndHashAlgorithm.rsa_pss_rsae_sha384,
            SignatureAndHashAlgorithm.rsa_pss_rsae_sha512,
            SignatureAndHashAlgorithm.create(SignatureScheme.rsa_pkcs1_sha256),
            SignatureAndHashAlgorithm.create(SignatureScheme.rsa_pkcs1_sha384),
            SignatureAndHashAlgorithm.create(SignatureScheme.rsa_pkcs1_sha512),
            SignatureAndHashAlgorithm.create(SignatureScheme.ecdsa_sha1),
            SignatureAndHashAlgorithm.create(SignatureScheme.rsa_pkcs1_sha1)
        );

        addDelegatedCredentialsExtension(clientExtensions,
            SignatureAndHashAlgorithm.create(SignatureScheme.ecdsa_secp256r1_sha256),
            SignatureAndHashAlgorithm.create(SignatureScheme.ecdsa_secp384r1_sha384),
            SignatureAndHashAlgorithm.create(SignatureScheme.ecdsa_secp521r1_sha512),
            SignatureAndHashAlgorithm.create(SignatureScheme.ecdsa_sha1)
        );

        addSupportedGroupsExtension(clientExtensions,
            NamedGroup.X25519MLKEM768,
            NamedGroup.x25519,
            NamedGroup.secp256r1,
            NamedGroup.secp384r1,
            NamedGroup.secp521r1
        );

        TlsExtensionsUtils.addRecordSizeLimitExtension(clientExtensions, 0x4001);
        TlsExtensionsUtils.addPSKKeyExchangeModesExtension(clientExtensions,
            new short[]{ PskKeyExchangeMode.psk_dhe_ke });
        clientExtensions.put(ExtensionType.signed_certificate_timestamp, TlsUtils.EMPTY_BYTES);
        clientExtensions.remove(ExtensionType.key_share);

        TlsExtensionsUtils.addCompressCertificateExtension(clientExtensions,
            new int[]{
                CertificateCompressionAlgorithm.zlib,
                CertificateCompressionAlgorithm.brotli,
                CertificateCompressionAlgorithm.zstd
            }
        );

        return new ExtensionOrder(
            "0-23-65281-10-11-35-16-5-34-18-51-43-13-45-28-27-65037",
            false
        );
    }
}
