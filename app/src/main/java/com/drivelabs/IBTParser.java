package com.drivelabs;

import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

import com.drivelabs.calculations.LapData;

public class IBTParser {
	public static void main(String[] args) throws IOException {
		
		Path filePath = Path.of("C:\\Users\\rorym\\OneDrive\\Documents\\iRacing\\telemetry\\fordmustanggt4_spa 2024 up 2026-12-06 12-34-07.ibt");

		byte[] fileData = Files.readAllBytes(filePath);
		
		ByteBuffer header = ByteBuffer.wrap(fileData);

		header.order(ByteOrder.LITTLE_ENDIAN);

		int version = header.getInt(0);
		int status = header.getInt(4);
		int tickRate = header.getInt(8);

		int sessionInfoLen = header.getInt(16);
		int sessionInfoOffset = header.getInt(20);

		int numVars = header.getInt(24);
		int varHeaderOffset = header.getInt(28);

		int numBuf = header.getInt(32);
		int bufLen = header.getInt(36);
		
		int speedOffset = -1;
		int speedType = -1;
		
		for (int i = 0; i < numVars; i++) {

		    int currentOffset = varHeaderOffset + (i * 144);

		    int varType = header.getInt(currentOffset);
		    int varOffset = header.getInt(currentOffset + 4);
		    int varCount = header.getInt(currentOffset + 8);

		    byte[] nameBytes = new byte[32];

		    header.position(currentOffset + 16);
		    header.get(nameBytes);

		    String variableName = new String(
		        nameBytes,
		        StandardCharsets.US_ASCII
		    ).replace("\u0000", "").trim();
		    
		    if (variableName.equals("Speed")) {
		        speedOffset = varOffset;
		        speedType = varType;
		    }
		}

		
		
		int bufferTickCount = header.getInt(48);
		int bufferOffset = header.getInt(52);
		int tickCountBegin = header.getInt(56);

		long sessionStartDate = header.getLong(112);

		double sessionStartTime = header.getDouble(120);
		double sessionEndTime = header.getDouble(128);

		int sessionLapCount = header.getInt(136);
		int sessionRecordCount = header.getInt(140);

		// Speed Telemetry
		
		TelemetryVariable speedVariable = findVariable(
			    header,
			    varHeaderOffset,
			    numVars,
			    "Speed"
			);

			if (speedVariable != null) {

			    for (int i = 0; i < 10; i++) {

			        double speed = getTelemetryValue(
			            header,
			            speedVariable,
			            bufferOffset,
			            bufLen,
			            i
			        );
			    }
			}
			
			// Throttle Telemetry
			
			TelemetryVariable throttleVariable = findVariable(
				    header,
				    varHeaderOffset,
				    numVars,
				    "Throttle"
				);
	
				
				// Braking Telemetry
				
				TelemetryVariable brakeVariable = findVariable(
					    header,
					    varHeaderOffset,
					    numVars,
					    "Brake"
					);	
				
				int brakingEvents = 0;
				boolean isBraking = false;
				double brakingStartSpeed = 0;
				double brakingStartTime = 0;

				for (int i = 0; i < sessionRecordCount; i++) {

				    double brake = getTelemetryValue(
				        header,
				        brakeVariable,
				        bufferOffset,
				        bufLen,
				        i
				    );

				    double sessionTime = header.getDouble(
				        bufferOffset + (i * bufLen)
				    );

				    if (brake > 0.05 && !isBraking) {

				        isBraking = true;
				        brakingStartTime = sessionTime;
				        brakingStartSpeed = getTelemetryValue(
				        	    header,
				        	    speedVariable,
				        	    bufferOffset,
				        	    bufLen,
				        	    i
				        	) * 3.6;

				    } else if (brake <= 0.05 && isBraking) {

				        isBraking = false;
				        brakingEvents++;

				        double duration = sessionTime - brakingStartTime;
				        double brakingEndSpeed = getTelemetryValue(
				        	    header,
				        	    speedVariable,
				        	    bufferOffset,
				        	    bufLen,
				        	    i
				        	) * 3.6;
				        
				        double speedLost = brakingStartSpeed - brakingEndSpeed;

				        double averageDeceleration =
				            ((brakingStartSpeed / 3.6) - (brakingEndSpeed / 3.6)) / duration;

				    }
				}

				
				// Lap calculator/finder
				
				TelemetryVariable lapVariable = findVariable(
					    header,
					    varHeaderOffset,
					    numVars,
					    "Lap"
					);
				
				ArrayList<LapData> laps = extractLaps(
					    header,
					    lapVariable,
					    bufferOffset,
					    bufLen,
					    sessionRecordCount
					);

					for (LapData lap : laps) {
					    System.out.println(lap);
					}

					TelemetryVariable lapDistVariable = findVariable(
					    header,
					    varHeaderOffset,
					    numVars,
					    "LapDistPct"
					);

					
					int previousLap = -1;

					for (int i = 0; i < sessionRecordCount; i++) {

					    int currentLap = (int) getTelemetryValue(
					        header,
					        lapVariable,
					        bufferOffset,
					        bufLen,
					        i
					    );

					    if (currentLap != previousLap) {

					        double sessionTime = header.getDouble(
					            bufferOffset + (i * bufLen)
					        );

					        previousLap = currentLap;
					    }
					}
					
					int previousLapNumber = -1;
					double previousLapTime = 0;

					for (int i = 0; i < sessionRecordCount; i++) {

					    int currentLap = (int) getTelemetryValue(
					        header,
					        lapVariable,
					        bufferOffset,
					        bufLen,
					        i
					    );

					    double sessionTime = header.getDouble(
					        bufferOffset + (i * bufLen)
					    );

					    if (currentLap > previousLapNumber) {

					        if (previousLapNumber >= 1) {

					            double lapDuration = sessionTime - previousLapTime;

					            
					        }

					        previousLapNumber = currentLap;
					        previousLapTime = sessionTime;
					    }
					}
				
	}
	
	private record TelemetryVariable(
		    int type,
		    int offset,
		    int count
		) {}
	
	private static TelemetryVariable findVariable(
		    ByteBuffer data,
		    int varHeaderOffset,
		    int numVars,
		    String targetName
		) {

		    for (int i = 0; i < numVars; i++) {

		        int currentOffset = varHeaderOffset + (i * 144);

		        int varType = data.getInt(currentOffset);
		        int varOffset = data.getInt(currentOffset + 4);
		        int varCount = data.getInt(currentOffset + 8);

		        byte[] nameBytes = new byte[32];

		        data.get(currentOffset + 16, nameBytes);

		        String variableName = new String(
		            nameBytes,
		            StandardCharsets.US_ASCII
		        ).replace("\u0000", "").trim();

		        if (variableName.equals(targetName)) {
		            return new TelemetryVariable(
		                varType, varOffset, varCount
		            );
		        }
		    }

		    return null;
		}
	
	private static double getTelemetryValue(
		    ByteBuffer data,
		    TelemetryVariable variable,
		    int bufferOffset,
		    int bufferLength,
		    int sampleIndex
		) {

		    int recordOffset = bufferOffset + (sampleIndex * bufferLength);

		    int valueOffset = recordOffset + variable.offset();

		    if (variable.count() != 1) {
		        throw new IllegalArgumentException(
		            "Array variables are not supported yet."
		        );
		    }

		    return switch (variable.type()) {
		        case 1 -> data.get(valueOffset) == 0 ? 0.0 : 1.0;
		        case 2, 3 -> data.getInt(valueOffset);
		        case 4 -> data.getFloat(valueOffset);
		        case 5 -> data.getDouble(valueOffset);
		        default -> throw new IllegalArgumentException(
		            "Unsupported telemetry type: " + variable.type()
		        );
		    };
		}
	

	private static ArrayList<LapData> extractLaps(
    ByteBuffer data,
    TelemetryVariable lapVariable,
    int bufferOffset,
    int bufferLength,
    int sessionRecordCount) {

	    ArrayList<LapData> laps = new ArrayList<>();
	
	    int previousLapNumber = -1;
	    double previousLapTime = 0;
	
	    for (int i = 0; i < sessionRecordCount; i++) {
	
	        int currentLap = (int) getTelemetryValue(
	            data,
	            lapVariable,
	            bufferOffset,
	            bufferLength,
	            i
	        );
	
	        double sessionTime = data.getDouble(
	            bufferOffset + (i * bufferLength)
	        );
	
	        if (currentLap > previousLapNumber) {
	
	            if (previousLapNumber >= 1) {
	
	                double lapDuration = sessionTime - previousLapTime;
	
	                laps.add(new LapData(
	                    previousLapNumber,
	                    lapDuration
	                ));
	            }
	
	            previousLapNumber = currentLap;
	            previousLapTime = sessionTime;
	        }
	    }
	
	    return laps;
	}

	

	public static ArrayList<LapData> loadLaps(Path filePath)
	        throws IOException {
	
	    byte[] fileData = Files.readAllBytes(filePath);
	
	    ByteBuffer data = ByteBuffer.wrap(fileData);
	    data.order(ByteOrder.LITTLE_ENDIAN);
	
	    int numVars = data.getInt(24);
	    int varHeaderOffset = data.getInt(28);
	    int bufLen = data.getInt(36);
	    int bufferOffset = data.getInt(52);
	    int sessionRecordCount = data.getInt(140);
	
	    TelemetryVariable lapVariable = findVariable(
	        data,
	        varHeaderOffset,
	        numVars,
	        "Lap"
	    );
	
	    if (lapVariable == null) {
	        throw new IllegalStateException(
	            "Lap telemetry variable not found."
	        );
	    }
	
	    return extractLaps(
	        data,
	        lapVariable,
	        bufferOffset,
	        bufLen,
	        sessionRecordCount
	    );
	}


	public static ArrayList<TelemetryPoint> loadBrakeData(
	        Path filePath, int lapNumber) throws IOException {
	
	    byte[] fileData = Files.readAllBytes(filePath);
	
	    ByteBuffer data = ByteBuffer.wrap(fileData);
	    data.order(ByteOrder.LITTLE_ENDIAN);
	
	    int numVars = data.getInt(24);
	    int varHeaderOffset = data.getInt(28);
	    int bufferLength = data.getInt(36);
	    int bufferOffset = data.getInt(52);
	    int sessionRecordCount = data.getInt(140);
	
	    TelemetryVariable lapVariable =
	        findVariable(data, varHeaderOffset, numVars, "Lap");
	
	    TelemetryVariable distanceVariable =
	        findVariable(data, varHeaderOffset, numVars, "LapDistPct");
	
	    TelemetryVariable brakeVariable =
	        findVariable(data, varHeaderOffset, numVars, "Brake");
	
	    if (lapVariable == null || distanceVariable == null || brakeVariable == null) {
	        throw new IllegalStateException("Required telemetry variable not found.");
	    }
	
	    ArrayList<TelemetryPoint> points = new ArrayList<>();
	
	    for (int i = 0; i < sessionRecordCount; i++) {
	
	        int currentLap = (int) getTelemetryValue(
	            data, lapVariable, bufferOffset, bufferLength, i
	        );
	
	        if (currentLap == lapNumber) {
	
	            double distance = getTelemetryValue(
	                data, distanceVariable, bufferOffset, bufferLength, i
	            );
	
	            double brake = getTelemetryValue(
	                data, brakeVariable, bufferOffset, bufferLength, i
	            );
	
	            points.add(new TelemetryPoint(
	                distance * 100,
	                brake * 100
	            ));
	        }
	    }
	
	    return points;
	}

	
}