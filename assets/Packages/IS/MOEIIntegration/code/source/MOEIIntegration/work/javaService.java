package MOEIIntegration.work;

// -----( IS Java Code Template v1.2

import com.wm.data.*;
import com.wm.util.Values;
import com.wm.app.b2b.server.Service;
import com.wm.app.b2b.server.ServiceException;
// --- <<IS-START-IMPORTS>> ---
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.Key;
import java.security.KeyFactory;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.SecureRandom;
import java.security.Signature;
import java.security.spec.AlgorithmParameterSpec;
import java.io.UnsupportedEncodingException;
import java.security.spec.KeySpec;
import java.security.spec.PKCS8EncodedKeySpec;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.Date;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.KeyGenerator;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import javax.xml.bind.DatatypeConverter;
// --- <<IS-END-IMPORTS>> ---

public final class javaService

{
	// ---( internal utility methods )---

	final static javaService _instance = new javaService();

	static javaService _newInstance() { return new javaService(); }

	static javaService _cast(Object o) { return (javaService)o; }

	// ---( server methods )---




	public static final void encryptData (IData pipeline)
        throws ServiceException
	{
		// --- <<IS-START(encryptData)>> ---
		// @subtype unknown
		// @sigtype java 3.5
		// [i] field:0:required userName
		// [i] field:0:required password
		// [i] field:0:required message
		// [i] field:0:required hashKey
		// [i] field:0:required algorithm
		// [o] field:0:required encryptUserName
		// [o] field:0:required encryptPassword
		// [o] field:0:required encryptMessage
		IDataCursor cursor = pipeline.getCursor();
		 String userName= IDataUtil.getString(cursor, "userName");
		 String password= IDataUtil.getString(cursor, "password");
		 String message= IDataUtil.getString(cursor,"message");
		 String key = IDataUtil.getString(cursor, "hashKey");
		 String definedAlgo = IDataUtil.getString(cursor, "algorithm");
		 String cipherAlgo="AES/CBC/PKCS5Padding";
		  
		 try{
			 String encryptedUserName = encryptData(userName.getBytes(Charset.forName("UTF-8").toString()), key,definedAlgo,cipherAlgo);
		     String encryptedPassword = encryptData(password.getBytes(Charset.forName("UTF-8").toString()), key,definedAlgo,cipherAlgo); 
		     
		    IDataUtil.put(cursor, "encryptUserName",encryptedUserName);
			IDataUtil.put(cursor, "encryptPassword",encryptedPassword);
			IDataUtil.put(cursor, "encryptMessage",signMessage(message, key,definedAlgo,cipherAlgo));
		 }
		 catch (Exception e) {
				e.printStackTrace();
			}
			
			
			
			
		// --- <<IS-END>> ---

                
	}

	// --- <<IS-START-SHARED>> ---
	public static String signMessage(String data, String key,String definedAlgo,String cipherAlgo) throws  NoSuchAlgorithmException,  UnsupportedEncodingException,InvalidKeyException, NoSuchPaddingException, InvalidAlgorithmParameterException, IllegalBlockSizeException, BadPaddingException {
	    // TODO Auto-generated method stub
	    data = normalizeXml(data);//normalize the xml        
	    return signMessage(data.getBytes(Charset.forName("UTF-8").toString()), key,definedAlgo,cipherAlgo);
	}
	private static String signMessage(byte[] data, String key,String definedAlgo,String cipherAlgo) throws NoSuchAlgorithmException, UnsupportedEncodingException, InvalidKeyException, NoSuchPaddingException, InvalidAlgorithmParameterException, IllegalBlockSizeException, BadPaddingException {
	    // TODO Auto-generated method stub                    
	    String hashedData = generateHash(data, "SHA-256");
	    return encryptHashData(hashedData, key,definedAlgo,cipherAlgo);
	}
	private static String normalizeXml(String data) {
	    // TODO Auto-generated method stub
	    String tmpXML = linearizeXml(data);
	    tmpXML = parseMessage(tmpXML);
	    tmpXML = stripNamespace(tmpXML);
	    return tmpXML;
	}
	private static String stripNamespace(String xml) {
	    // TODO Auto-generated method stub
	    return xml
	            .replaceAll("(<\\?[^<]*\\?>)?", "") // remove preamble /
	            .replaceAll("\\s+xmlns\\s*(:\\w)?\\s*=\\s*\\\"(?<url>[^\\\"]*)\\\"","") // remove xmlns declaration /
	            .replaceAll("xmlns.*?(\"|\').*?(\"|\')", "")
	            .replaceAll(" >", ">")
	            .replaceAll("(<)(\\w+:)(.*?>)", "$1$3") // remove opening tag prefix /
	            .replaceAll("(</)(\\w+:)(.*?>)", "$1$3"); // remove closing tags prefix /
	
	}
	private static String parseMessage(String message) {
	    // TODO Auto-generated method stub
	    Pattern pattern = Pattern.compile("(<[^>]*Body[^>]*>)");
	    Matcher matcher = pattern.matcher(message);
	    int startIndex = 0, endIndex = 0;
	    boolean startIndexSet = false;	
	    while(matcher.find()) {
	        if (!matcher.group().contains("soapenv")) {
	            if (!startIndexSet) {
	                startIndex = matcher.start();
	                startIndexSet = true;
	            } else {
	                endIndex = matcher.end();
	            }
	        }
	    }
	    return message.substring(startIndex, endIndex);
	    }
	private static String linearizeXml(String data) {
	    // TODO Auto-generated method stub
	    return data.trim().replaceAll("\\s+(?=[>,<])", "").replaceAll("/\\r?\\n|\\r/g", " ");
	}
	private static String encryptData(byte[] data, String key,String definedAlgo,String cipherAlgo) throws InvalidKeyException, NoSuchAlgorithmException, NoSuchPaddingException, InvalidAlgorithmParameterException, IllegalBlockSizeException, BadPaddingException {
	    byte[] keyBytes =decodeHex(key);
	    SecretKey keySpec = new SecretKeySpec(keyBytes, definedAlgo);
	    IvParameterSpec ivSpec = generateIV();        
	    data = encryption(cipherAlgo, keySpec, ivSpec, data);
	    data = appendIvToEncryptedData(data, ivSpec.getIV());        
	    return encodeBase64(data);
	}
	private static byte[] encryption(String algorithm, Key key, AlgorithmParameterSpec param, byte[] data) throws NoSuchAlgorithmException, NoSuchPaddingException, InvalidKeyException, InvalidAlgorithmParameterException, IllegalBlockSizeException, BadPaddingException {
	    // TODO Auto-generated method stub        
	        Cipher cipher = Cipher.getInstance(algorithm);
	        cipher.init(Cipher.ENCRYPT_MODE, key, param);
	        byte[] encryptedData = cipher.doFinal(data);
	        return encryptedData;        
	}
	private static IvParameterSpec generateIV() {
	    // TODO Auto-generated method stub
	    byte[] iv = new byte[16];
	    SecureRandom random = new SecureRandom();
	    random.nextBytes(iv);
	    return new IvParameterSpec(iv);
	}
	private static String encryptHashData(String hashedData, String key,String definedAlgo,String cipherAlgo) throws UnsupportedEncodingException, InvalidKeyException, NoSuchAlgorithmException, NoSuchPaddingException, InvalidAlgorithmParameterException, IllegalBlockSizeException, BadPaddingException {
	    // TODO Auto-generated method stub
	    return encryptData(hashedData.getBytes(Charset.forName("UTF-8").toString()), key,definedAlgo,cipherAlgo);
	}
	static byte[] decodeHex(String data) {
	    // TODO Auto-generated method stub
	    return DatatypeConverter.parseHexBinary(data);
	}
	static String encodeBase64(byte[] data) {
	    // TODO Auto-generated method stub
	    return DatatypeConverter.printBase64Binary(data);
	}
	private static byte[] appendIvToEncryptedData(byte[] eData, byte[] iv) {
	    // TODO Auto-generated method stub
	    byte[] encryptedIVAndText = new byte[16 + eData.length];
	    System.arraycopy(iv, 0, encryptedIVAndText, 0, 16);
	    System.arraycopy(eData, 0, encryptedIVAndText, 16, eData.length);        
	    return encryptedIVAndText;
	}
	private static String generateHash(byte[] data, String sha256) throws NoSuchAlgorithmException {
	    // TODO Auto-generated method stub
	    MessageDigest md = MessageDigest.getInstance(sha256);
	    byte[] hashedData = md.digest(data);
	    return encodeBase64(hashedData);
	}
		
		
		
	// --- <<IS-END-SHARED>> ---
}

