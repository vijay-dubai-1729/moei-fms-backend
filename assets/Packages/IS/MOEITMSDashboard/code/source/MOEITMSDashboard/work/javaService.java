package MOEITMSDashboard.work;

// -----( IS Java Code Template v1.2

import com.wm.data.*;
import com.wm.util.Values;
import com.wm.app.b2b.server.Service;
import com.wm.app.b2b.server.ServiceException;
// --- <<IS-START-IMPORTS>> ---
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;
// --- <<IS-END-IMPORTS>> ---

public final class javaService

{
	// ---( internal utility methods )---

	final static javaService _instance = new javaService();

	static javaService _newInstance() { return new javaService(); }

	static javaService _cast(Object o) { return (javaService)o; }

	// ---( server methods )---




	public static final void generateStatistics (IData pipeline)
        throws ServiceException
	{
		// --- <<IS-START(generateStatistics)>> ---
		// @sigtype java 3.5
		// [i] field:0:required inputJson
		// [o] field:0:required outputJson
		IDataCursor pipelineCursor = pipeline.getCursor();
		String	inputJson = IDataUtil.getString( pipelineCursor, "inputJson");
		pipelineCursor.destroy(); 
		
		try {
			ObjectMapper mapper = new ObjectMapper();
			HashMap<String, Object> inputData = mapper.readValue(inputJson, HashMap.class);
			HashMap<String, Object> summary = (HashMap<String, Object>) inputData.get("summary");
			ArrayList<HashMap<String, Object>> seriesOutputList = new ArrayList<HashMap<String, Object>>();
			Double totalSeriesValueCount = 0.0;
			// Parsing Series and converting to Hour by multiplying with 3.6
			for(HashMap<String, Object> series : (ArrayList<HashMap<String, Object>>) inputData.get("series")) {
				HashMap<String, Object> tempSeries = new HashMap<String, Object>();
				String seriesName = String.valueOf(series.get("name"));
				tempSeries.put("name", seriesName);
				
				ArrayList<HashMap<String, String>> valueOutputList = new ArrayList<HashMap<String, String>>();
				List<List<Double>> inputValues = (List<List<Double>>) series.get("values");
				for(List<Double> inputValue : inputValues) {
					HashMap<String, String> valueOutput = new HashMap<String, String>();
					BigDecimal vehicleCount = (inputValue.get(1) != null && !inputValue.get(1).isNaN())
						    ? new BigDecimal(inputValue.get(1)) : BigDecimal.ZERO;
					valueOutput.put("time", new BigDecimal(inputValue.get(0)).toPlainString());
					if(seriesName.contains("speed")) {
						vehicleCount = vehicleCount.multiply(new BigDecimal(3.6));
					}
					vehicleCount = vehicleCount.setScale(2, RoundingMode.HALF_UP);
				    valueOutput.put("vehicle", vehicleCount.toPlainString());
				    totalSeriesValueCount = totalSeriesValueCount + vehicleCount.doubleValue();
					valueOutputList.add(valueOutput);
				}
				tempSeries.put("values", valueOutputList);
				seriesOutputList.add(tempSeries);
			}
			// 
			if(String.valueOf(((HashMap<String, Object>) inputData.get("info")).get("metric")).toLowerCase().contains("speed")) {
				for (Map.Entry<String, Object> entry : summary.entrySet()) {
				    String key = entry.getKey();
				    HashMap<String, Object> obj = (HashMap<String, Object>) entry.getValue();
				    for (Map.Entry<String, Object> en : obj.entrySet()) {
				    	String keyEn = en.getKey();
				    	BigDecimal valEn = (en.getValue() != null)
							    ? new BigDecimal(String.valueOf(en.getValue()))
							    	    : BigDecimal.ZERO;
				    	if(keyEn.toLowerCase().contains("speed")) {
				    		en.setValue(valEn.multiply(new BigDecimal(3.6)).setScale(2, RoundingMode.HALF_UP));
				    	}
				    }
				}
			}
			inputData.put("series", seriesOutputList);
			inputData.put("seriesCount", totalSeriesValueCount.toString());
			
			HashMap<String, Object> result = new HashMap<String, Object>();
			result.put("output", inputData);
			IDataCursor pipelineCursor1 = pipeline.getCursor();
			IDataUtil.put( pipelineCursor1, "outputJson", mapper.writeValueAsString(result));
			pipelineCursor1.destroy(); 
		}catch (Exception e) {
			
		}
			
		// --- <<IS-END>> ---

                
	}



	public static final void prepareLocations (IData pipeline)
        throws ServiceException
	{
		// --- <<IS-START(prepareLocations)>> ---
		// @sigtype java 3.5
		// [i] field:0:required countriesJsonString
		// [i] field:1:required locations
		// [o] field:0:required outputJson
		IDataCursor pipelineCursor = pipeline.getCursor();
		String	countriesJsonString = IDataUtil.getString( pipelineCursor, "countriesJsonString");
		String[] locations = IDataUtil.getStringArray( pipelineCursor, "locations"); 
		pipelineCursor.destroy(); 
		
		try {
			ObjectMapper mapper = new ObjectMapper();
			HashMap<String, Object> countries = mapper.readValue(countriesJsonString, HashMap.class);
			ArrayList<HashMap<String, Object>> finalOutput = new ArrayList();
			for(String location : locations) {
				HashMap<String, Object> locationOutput = new HashMap<String, Object>();
				String[] splittedLocation = location.split("-");
				System.out.println(splittedLocation);
				if(splittedLocation.length == 3) {
					HashMap<String, Object> place = (HashMap<String, Object>) ((HashMap<String, Object>) ((HashMap<String, Object>) countries.get(String.valueOf(splittedLocation[0]))).get("places")).get(splittedLocation[1]); //["places"][splittedLocation[1]];
					HashMap<String, Object> directionInput = (HashMap<String, Object>) ((HashMap<String, Object>) place.get("directions")).get(String.valueOf(splittedLocation[2]));
					locationOutput.put("id", directionInput.get("id"));
					locationOutput.put("name", directionInput.get("name"));
					locationOutput.put("direction", ((HashMap<String, String>) directionInput.get("descriptions")).get("direction"));
					locationOutput.put("place", String.valueOf(((HashMap<String, Object>) place.get("descriptions")).get("place")));
					
					HashMap<String, String> geoLocation = new HashMap<String, String>();
					geoLocation.put("latitude", String.valueOf(((HashMap<String, String>) place.get("geo")).get("latitude")));
					geoLocation.put("longitude", String.valueOf(((HashMap<String, String>) place.get("geo")).get("longitude")));
					locationOutput.put("geoLocation", geoLocation);
					
					HashMap<String, Object> lanesInput = (HashMap<String, Object>) directionInput.get("lanes");
					HashMap<String, Object> laneOutput = new HashMap<String, Object>();
					ArrayList<HashMap<String, Object>> laneList = new ArrayList<HashMap<String,Object>>();
					for(String key : lanesInput.keySet()) {
						HashMap<String, Object> li = (HashMap<String, Object>) lanesInput.get(key);
						laneOutput.put("id", li.get("id"));
						laneOutput.put("name", li.get("name"));
						laneOutput.put("place", String.valueOf(((HashMap<String, Object>) li.get("descriptions")).get("place")));
						
						HashMap<String, String> laneGeoLocation = new HashMap<String, String>();
						laneGeoLocation.put("latitude", String.valueOf(((HashMap<String, String>) place.get("geo")).get("latitude")));
						laneGeoLocation.put("longitude", String.valueOf(((HashMap<String, String>) place.get("geo")).get("longitude")));
						laneOutput.put("geoLocation", laneGeoLocation);
						laneList.add(laneOutput);
					}
					locationOutput.put("lanes", laneList);
					finalOutput.add(locationOutput);
				}
			}
			HashMap<String, Object> result = new HashMap<String, Object>();
			result.put("output", finalOutput);
			IDataCursor pipelineCursor1 = pipeline.getCursor();
			IDataUtil.put( pipelineCursor1, "outputJson", mapper.writeValueAsString(result));
			pipelineCursor1.destroy(); 
		}catch (Exception e) {
			
		}
		// --- <<IS-END>> ---

                
	}



	public static final void prepareTrafficIncidents (IData pipeline)
        throws ServiceException
	{
		// --- <<IS-START(prepareTrafficIncidents)>> ---
		// @sigtype java 3.5
		// [i] field:0:required inputJson
		// [o] field:0:required outputJson
		IDataCursor pipelineCursor = pipeline.getCursor();
		String	inputJson = IDataUtil.getString( pipelineCursor, "inputJson");
		pipelineCursor.destroy(); 
		
		try {
			ObjectMapper mapper = new ObjectMapper();
			HashMap<String, Object> inputData = mapper.readValue(inputJson, HashMap.class);
			Double totalSeriesValueCount = 0.0;
			for(HashMap<String, Object> incident : (ArrayList<HashMap<String, Object>>) inputData.get("incidents")) {
				HashMap<String, Object> tempCoord = new HashMap<String, Object>();
				
				HashMap<String, Object> geometry = (HashMap<String, Object>) incident.get("geometry");
				ArrayList<HashMap<String, String>> coordOutputList = new ArrayList<HashMap<String, String>>();
				List<List<Double>> inputValues = (List<List<Double>>) geometry.get("coordinates");
				for(List<Double> inputValue : inputValues) {
					HashMap<String, String> coordOutput = new HashMap<String, String>();
					coordOutput.put("long", String.format("%.10f", inputValue.get(0)));
					coordOutput.put("lat", String.format("%.10f", inputValue.get(1)));
					coordOutputList.add(coordOutput);
				}
				geometry.put("coordinates", coordOutputList);
			}
			HashMap<String, Object> result = new HashMap<String, Object>();
			result.put("output", inputData);
			IDataCursor pipelineCursor1 = pipeline.getCursor();
			IDataUtil.put( pipelineCursor1, "outputJson", mapper.writeValueAsString(result));
			pipelineCursor1.destroy(); 
		}catch (Exception e) {
			
		}
		
			
		// --- <<IS-END>> ---

                
	}
}

