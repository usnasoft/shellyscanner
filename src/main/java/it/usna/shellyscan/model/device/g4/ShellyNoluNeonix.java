package it.usna.shellyscan.model.device.g4;

import java.net.InetAddress;

public class ShellyNoluNeonix extends ShellyNoluFloor {
	public static final String ID = "NoluNeonix";
	public static final String MODEL = "S4IC-0A1PWWMIC";
	
	public ShellyNoluNeonix(InetAddress address, int port, String hostname) {
		super(address, port, hostname);
	}

	@Override
	public String getTypeName() {
		return "Shelly Nolu Neonix";
	}
	
	@Override
	public String getTypeID() {
		return ID;
	}
	
	@Override
	public String getModelID() {
		return MODEL;
	}
}