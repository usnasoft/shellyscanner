package it.usna.shellyscan.model.device.g4;

import java.net.InetAddress;

public class ShellyNoluBars extends ShellyNoluMosaic {
	public static final String ID = "NoluBars";
	public static final String MODEL = "S4NL-0A11EUB";
	
	public ShellyNoluBars(InetAddress address, int port, String hostname) {
		super(address, port, hostname);
	}

	@Override
	public String getTypeName() {
		return "Shelly Nolu Bars";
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