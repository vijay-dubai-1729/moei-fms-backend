package PSUtilities;

// -----( IS Java Code Template v1.2

import com.wm.data.*;
import com.wm.util.Values;
import com.wm.app.b2b.server.Service;
import com.wm.app.b2b.server.ServiceException;
// --- <<IS-START-IMPORTS>> ---
import java.text.SimpleDateFormat;
import java.util.Date;
// --- <<IS-END-IMPORTS>> ---

public final class javaServices

{
	// ---( internal utility methods )---

	final static javaServices _instance = new javaServices();

	static javaServices _newInstance() { return new javaServices(); }

	static javaServices _cast(Object o) { return (javaServices)o; }

	// ---( server methods )---




	public static final void dateTimeFormat (IData pipeline)
        throws ServiceException
	{
		// --- <<IS-START(dateTimeFormat)>> ---
		// @sigtype java 3.5
		// [i] field:0:required dateString
		// [i] field:0:required currentFormat
		// [i] field:0:required desiredFormat
		// [o] field:0:required formattedDate
		
		// Create a cursor for the pipeline
		IDataCursor cursor = pipeline.getCursor();
		
		try {
		    // Retrieve the date string, current format, and desired format from the pipeline
		    String dateString = IDataUtil.getString(cursor, "dateString");
		    String currentFormat = IDataUtil.getString(cursor, "currentFormat");
		    String desiredFormat = IDataUtil.getString(cursor, "desiredFormat");
		    
		    if (dateString == null || dateString.isEmpty()) {
		        throw new ServiceException("Date string is missing or empty.");
		    }
		    if (currentFormat == null || currentFormat.isEmpty()) {
		        throw new ServiceException("Current format is missing or empty.");
		    }
		    if (desiredFormat == null || desiredFormat.isEmpty()) {
		        throw new ServiceException("Desired format is missing or empty.");
		    }
		
		    // Define input and output date formats
		    SimpleDateFormat inputFormat = new SimpleDateFormat(currentFormat);
		    SimpleDateFormat outputFormat = new SimpleDateFormat(desiredFormat);
		
		    // Parse the input date string
		    Date date = inputFormat.parse(dateString);
		
		    // Format the date to the desired output format
		    String formattedDate = outputFormat.format(date);
		    
		    // Put the formatted date back into the pipeline
		    IDataUtil.put(cursor, "formattedDate", formattedDate);
		} catch (Exception e) {
		    throw new ServiceException("Error parsing date: " + e.getMessage());
		} finally {
		    // Always free the cursor to prevent memory leaks
		    cursor.destroy();
		}
		// --- <<IS-END>> ---

                
	}



	public static final void getUserID (IData pipeline)
        throws ServiceException
	{
		// --- <<IS-START(getUserID)>> ---
		// @sigtype java 3.5
		// [o] field:0:required sessionID
		// [o] field:0:required userId
 String sessionId = null;
 String name = null;
	 
    if (Service.getSession() != null)     {
        try {
            sessionId = Service.getSession().getSessionID();
            name = Service.getSession().getUser().getName();
        } catch (Exception e) {
            throw new RuntimeException("Unable to retrieve the session ID : " + e);
        }
    }

    IDataCursor c = pipeline.getCursor();
    IDataUtil.put(c, "sessionID", sessionId);
	    
    if (name != null && !name.equals("Default") && !name.equals("webTaskUser"))
    		IDataUtil.put(c, "userId", name);
	    

    c.destroy();
		// --- <<IS-END>> ---

                
	}
}

