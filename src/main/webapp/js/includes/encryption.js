async function encryptData(jsonData) {
    const publicKeyPem = `-----BEGIN PUBLIC KEY-----
MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAq9Ov/H8L0kDTG37aG7RcasEgxbvNAAsNr38KsqAh/b+99B5zpc3Ju2i+o6TjqsQ664IETCG1inMqUw5RX2Dm1GUjWr6XTth6Y6fCb/Eu5yfAvtiXjdB5Tfb/oXiIAHoE46qY2BIBR5HIDOpwu3PMqRHyMgNUXx3vD303Jf9iXurwfykNasUtrDRcwxus5S/dp95nDtzgRiI+gKoMVrtPkx2bYMVu8gvUxkE64d3efs3Am3CCyJYGrPk8LRmxKVeo1ojr8p5o1PZvYhBMGbSUjQplWVI6DVwnIAhM7aI4/wziL0fCR1QSm0dm2d3ggfTnSYiz9/1FtQ3RmyI1YIhPzwIDAQAB
-----END PUBLIC KEY-----`;

    // 1. Generate AES key
    const aesKey = await crypto.subtle.generateKey(
        {name: "AES-CBC", length: 256},
        true,
        ["encrypt", "decrypt"]
    );

    // 2. Export raw AES key (32 bytes)
    const rawKey = await crypto.subtle.exportKey("raw", aesKey);
    const base64Key = arrayBufferToBase64(rawKey); // text form

    // 3. Encrypt data with AES
    const iv = crypto.getRandomValues(new Uint8Array(16));
    const encoder = new TextEncoder();
    const data = encoder.encode(jsonData);

    const encrypted = await crypto.subtle.encrypt(
        {name: "AES-CBC", iv},
        aesKey,
        data
    );

    // 4. Encrypt AES key with RSA/PKCS1
    const encryptor = new JSEncrypt();
    encryptor.setPublicKey(publicKeyPem);
    const encryptedAesKey = encryptor.encrypt(base64Key);

    return {
        cipherText: arrayBufferToBase64(encrypted),
        iv: arrayBufferToBase64(iv),
        encryptedAesKey: encryptedAesKey
    };
}

function arrayBufferToBase64(buffer) {
    let binary = '';
    const bytes = new Uint8Array(buffer);
    const chunkSize = 0x8000;
    for (let i = 0; i < bytes.length; i += chunkSize) {
        binary += String.fromCharCode.apply(null, bytes.subarray(i, i + chunkSize));
    }
    return btoa(binary);
}