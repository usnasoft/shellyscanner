package it.usna.shellyscan.model.device.g4;

import java.net.InetAddress;

public class ShellyNoluTrigon extends ShellyNoluMosaic {
	public static final String ID = "NoluTrigon";
	public static final String MODEL = "S4NL-0A11EUT";
	
	public ShellyNoluTrigon(InetAddress address, int port, String hostname) {
		super(address, port, hostname);
	}

	@Override
	public String getTypeName() {
		return "Shelly Nolu Trigon";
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