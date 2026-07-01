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
			Double totalLightValueCount = 0.0;
			Double totalHeavyValueCount = 0.0;
			Boolean isSumVarPresent = summary.containsKey("sum") ? true : false;
			HashMap<String,Double> sumValues = new HashMap<String,Double>();
			String infoMetricName = String.valueOf(((HashMap<String, Object>) inputData.get("info")).get("metric"));
			
			for(HashMap<String, Object> series : (ArrayList<HashMap<String, Object>>) inputData.get("series")) {
				HashMap<String, Object> tempSeries = new HashMap<String, Object>();
				String seriesName = String.valueOf(series.get("name"));
				tempSeries.put("name", seriesName);
				
				ArrayList<HashMap<String, String>> valueOutputList = new ArrayList<HashMap<String, String>>();
				List<List<Object>> inputValues = (List<List<Object>>) series.get("values");
				for(List<Object> inputValue : inputValues) {
					HashMap<String, String> valueOutput = new HashMap<String, String>();
					BigDecimal vehicleCount = new BigDecimal(toDouble(inputValue.get(1)));
				    valueOutput.put("time", new BigDecimal(toDouble(inputValue.get(0))).toPlainString());
					// Converting m/s to km/hr for speed
					if(infoMetricName.toLowerCase().contains("speed")) {
						vehicleCount = vehicleCount.multiply(new BigDecimal(3.6));
					}
					// Converting value to percentage for occupancy
					if(infoMetricName.toLowerCase().contains("occupancy")) {
						vehicleCount = vehicleCount.multiply(new BigDecimal(100));
					}
					vehicleCount = vehicleCount.setScale(2, RoundingMode.HALF_UP);
					// If sum is not provided by Neuocar, summing up all the value for a series name
					if(!isSumVarPresent) {
						if(sumValues.containsKey(seriesName)) {
							Double sumValue = sumValues.get(seriesName).doubleValue();
							sumValues.put(seriesName, sumValue + vehicleCount.doubleValue());
						} else {
							sumValues.put(seriesName, vehicleCount.doubleValue());
						}
					}
				    valueOutput.put("vehicle", vehicleCount.toPlainString());
				    if(infoMetricName.toLowerCase().contains("density")){
				    	valueOutput.put("label", getDensityLabel(vehicleCount.doubleValue()));
				    }
				    totalSeriesValueCount = totalSeriesValueCount + vehicleCount.doubleValue();
					valueOutputList.add(valueOutput);
				}
				// getting the average of the series value
				if(!isSumVarPresent) {
					if(sumValues.containsKey(seriesName)) {
						Double sumValue = sumValues.get(seriesName).doubleValue();
						sumValues.put(seriesName, (sumValue / inputValues.size()));
					}
				}
				tempSeries.put("values", valueOutputList);
				seriesOutputList.add(tempSeries);
			}
			// Converting the values in the summary object
			if(infoMetricName.toLowerCase().contains("speed") || infoMetricName.toLowerCase().contains("occupancy")
					|| infoMetricName.toLowerCase().contains("density")) {
				for (Map.Entry<String, Object> entry : summary.entrySet()) {
				    String key = entry.getKey();
				    HashMap<String, Object> obj = (HashMap<String, Object>) entry.getValue();
				    for (Map.Entry<String, Object> en : obj.entrySet()) {
				    	String keyEn = en.getKey();
				    	BigDecimal valEn = (en.getValue() != null)
							    ? new BigDecimal(String.valueOf(en.getValue()))
							    	    : BigDecimal.ZERO;
				    	if(infoMetricName.toLowerCase().contains("speed")) {
				    		en.setValue(valEn.multiply(new BigDecimal(3.6)).setScale(2, RoundingMode.HALF_UP));
				    	}
				    	if(infoMetricName.toLowerCase().contains("occupancy")) {
				    		en.setValue(valEn.multiply(new BigDecimal(100)).setScale(2, RoundingMode.HALF_UP));
				    	}
				    	// For vt-los, based on the value assigning the label
				    	if(infoMetricName.toLowerCase().contains("density") && (key.toLowerCase().contains("avg") || key.toLowerCase().contains("latest"))) {
				    		obj.put("label", getDensityLabel(valEn.doubleValue()));
				    	}
				    }
				}
			}
			if(!isSumVarPresent) {
				summary.put("sum", sumValues);
			}
			if(infoMetricName.toLowerCase().contains("vt-vol-byclass-lh")) {
				BigDecimal lightDecimalValue = (((HashMap<String, Object>) summary.get("sum")).get("light") != null)
					    ? new BigDecimal(String.valueOf(((HashMap<String, Object>) summary.get("sum")).get("light")))
					    	    : BigDecimal.ZERO;
				BigDecimal heavyDecimalValue = (((HashMap<String, Object>) summary.get("sum")).get("heavy") != null)
					    ? new BigDecimal(String.valueOf(((HashMap<String, Object>) summary.get("sum")).get("heavy")))
					    	    : BigDecimal.ZERO;
				totalLightValueCount =  lightDecimalValue.doubleValue();
				totalHeavyValueCount = heavyDecimalValue.doubleValue();
		    }
			inputData.put("series", seriesOutputList);
			inputData.put("seriesCount", totalSeriesValueCount.toString());
			inputData.put("totalLightValueCount", totalLightValueCount.toString());
			inputData.put("totalHeavyValueCount", totalHeavyValueCount.toString());
			
			HashMap<String, Object> result = new HashMap<String, Object>();
			result.put("output", inputData);
			IDataCursor pipelineCursor1 = pipeline.getCursor();
			IDataUtil.put( pipelineCursor1, "outputJson", mapper.writeValueAsString(result));
			pipelineCursor1.destroy(); 
		}catch (Exception e) {
			IDataCursor pipelineCursor1 = pipeline.getCursor();
			IDataUtil.put( pipelineCursor1, "outputJson", e.getMessage());
			pipelineCursor1.destroy();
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

	// --- <<IS-START-SHARED>> ---
	public static final String getDensityLabel(Double value) {
		if(value <= 7.5) return "A";
		else if(value >= 7.5 && value <= 12.5) return "B";
		else if(value <=18.5 && value >= 12.5) return "C";
		else if(value <= 26.5 && value >=18.5) return "D";
		else if(value >= 26.5 && value <= 42) return "E";
		else if(value > 42) return "F";
		return null;
		
	}
	
	private static double toDouble(Object val) {
	    if (val == null) return 0.0;
	    if (val instanceof Number) {
	        double d = ((Number) val).doubleValue();
	        return Double.isNaN(d) ? 0.0 : d;
	    }
	    try {
	        return Double.parseDouble(String.valueOf(val));
	    } catch (NumberFormatException e) {
	        return 0.0;
	    }
	}
	// --- <<IS-END-SHARED>> ---
}

