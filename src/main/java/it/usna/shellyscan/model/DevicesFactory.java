package it.usna.shellyscan.model;

import java.io.IOException;
import java.net.InetAddress;
import java.util.concurrent.TimeUnit;

import org.eclipse.jetty.client.HttpClient;
import org.eclipse.jetty.http.HttpStatus;
import org.eclipse.jetty.websocket.client.WebSocketClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import it.usna.shellyscan.Main;
import it.usna.shellyscan.model.device.ShellyAbstractDevice;
import it.usna.shellyscan.model.device.ShellyGenericUnmanagedImpl;
import it.usna.shellyscan.model.device.blu.AbstractBTHomeDevice;
import it.usna.shellyscan.model.device.blu.BTHomeDevice;
import it.usna.shellyscan.model.device.blu.BluTRV;
import it.usna.shellyscan.model.device.blu.ShellyBTHomeUnmanaged;
import it.usna.shellyscan.model.device.g1.AbstractG1Device;
import it.usna.shellyscan.model.device.g1.Button1;
import it.usna.shellyscan.model.device.g1.Shelly1;
import it.usna.shellyscan.model.device.g1.Shelly1L;
import it.usna.shellyscan.model.device.g1.Shelly1PM;
import it.usna.shellyscan.model.device.g1.Shelly2;
import it.usna.shellyscan.model.device.g1.Shelly25;
import it.usna.shellyscan.model.device.g1.Shelly3EM;
import it.usna.shellyscan.model.device.g1.ShellyBulb;
import it.usna.shellyscan.model.device.g1.ShellyDUO;
import it.usna.shellyscan.model.device.g1.ShellyDUORGB;
import it.usna.shellyscan.model.device.g1.ShellyDW;
import it.usna.shellyscan.model.device.g1.ShellyDW2;
import it.usna.shellyscan.model.device.g1.ShellyDimmer;
import it.usna.shellyscan.model.device.g1.ShellyDimmer2;
import it.usna.shellyscan.model.device.g1.ShellyEM;
import it.usna.shellyscan.model.device.g1.ShellyFlood;
import it.usna.shellyscan.model.device.g1.ShellyG1Unmanaged;
import it.usna.shellyscan.model.device.g1.ShellyHT;
import it.usna.shellyscan.model.device.g1.ShellyI3;
import it.usna.shellyscan.model.device.g1.ShellyMotion;
import it.usna.shellyscan.model.device.g1.ShellyMotion2;
import it.usna.shellyscan.model.device.g1.ShellyPlug;
import it.usna.shellyscan.model.device.g1.ShellyPlugE;
import it.usna.shellyscan.model.device.g1.ShellyPlugS;
import it.usna.shellyscan.model.device.g1.ShellyPlugUS;
import it.usna.shellyscan.model.device.g1.ShellyRGBW2;
import it.usna.shellyscan.model.device.g1.ShellyTRV;
import it.usna.shellyscan.model.device.g1.ShellyUNI;
import it.usna.shellyscan.model.device.g1.modules.LoginManagerG1;
import it.usna.shellyscan.model.device.g2.AbstractG2Device;
import it.usna.shellyscan.model.device.g2.ShellyG2Unmanaged;
import it.usna.shellyscan.model.device.g2.ShellyGateway;
import it.usna.shellyscan.model.device.g2.ShellyMini1;
import it.usna.shellyscan.model.device.g2.ShellyMini1PM;
import it.usna.shellyscan.model.device.g2.ShellyMiniPM;
import it.usna.shellyscan.model.device.g2.ShellyPlus0_10VDimmer;
import it.usna.shellyscan.model.device.g2.ShellyPlus1;
import it.usna.shellyscan.model.device.g2.ShellyPlus1PM;
import it.usna.shellyscan.model.device.g2.ShellyPlus2PM;
import it.usna.shellyscan.model.device.g2.ShellyPlusHT;
import it.usna.shellyscan.model.device.g2.ShellyPlusPlugIT;
import it.usna.shellyscan.model.device.g2.ShellyPlusPlugS;
import it.usna.shellyscan.model.device.g2.ShellyPlusPlugUK;
import it.usna.shellyscan.model.device.g2.ShellyPlusPlugUS;
import it.usna.shellyscan.model.device.g2.ShellyPlusRGBW;
import it.usna.shellyscan.model.device.g2.ShellyPlusSmoke;
import it.usna.shellyscan.model.device.g2.ShellyPlusUNI;
import it.usna.shellyscan.model.device.g2.ShellyPlusi4;
import it.usna.shellyscan.model.device.g2.ShellyPro1;
import it.usna.shellyscan.model.device.g2.ShellyPro1PM;
import it.usna.shellyscan.model.device.g2.ShellyPro2;
import it.usna.shellyscan.model.device.g2.ShellyPro2CB;
import it.usna.shellyscan.model.device.g2.ShellyPro2PM;
import it.usna.shellyscan.model.device.g2.ShellyPro3;
import it.usna.shellyscan.model.device.g2.ShellyPro3EM;
import it.usna.shellyscan.model.device.g2.ShellyPro4PM;
import it.usna.shellyscan.model.device.g2.ShellyProDimmer1;
import it.usna.shellyscan.model.device.g2.ShellyProDimmer2;
import it.usna.shellyscan.model.device.g2.ShellyProDualCover;
import it.usna.shellyscan.model.device.g2.ShellyProEM50;
import it.usna.shellyscan.model.device.g2.ShellyProRGBWW;
import it.usna.shellyscan.model.device.g2.ShellyWallDimmer;
import it.usna.shellyscan.model.device.g2.WallDisplay;
import it.usna.shellyscan.model.device.g2.WallDisplayX2i;
import it.usna.shellyscan.model.device.g2.modules.LoginManagerG2;
import it.usna.shellyscan.model.device.g3.AbstractG3Device;
import it.usna.shellyscan.model.device.g3.PbSOgemraySW40;
import it.usna.shellyscan.model.device.g3.PbSXT1St1820;
import it.usna.shellyscan.model.device.g3.PbSXT1St802;
import it.usna.shellyscan.model.device.g3.Shelly0_10VPMG3;
import it.usna.shellyscan.model.device.g3.Shelly1G3;
import it.usna.shellyscan.model.device.g3.Shelly1LG3;
import it.usna.shellyscan.model.device.g3.Shelly1PMG3;
import it.usna.shellyscan.model.device.g3.Shelly2LG3;
import it.usna.shellyscan.model.device.g3.Shelly2PMG3;
import it.usna.shellyscan.model.device.g3.Shelly3EM63;
import it.usna.shellyscan.model.device.g3.ShellyBulbDuoG3;
import it.usna.shellyscan.model.device.g3.ShellyBulbRGBG3;
import it.usna.shellyscan.model.device.g3.ShellyCamera;
import it.usna.shellyscan.model.device.g3.ShellyDimmerG3;
import it.usna.shellyscan.model.device.g3.ShellyEMG3;
import it.usna.shellyscan.model.device.g3.ShellyG3Unmanaged;
import it.usna.shellyscan.model.device.g3.ShellyGatewayG3;
import it.usna.shellyscan.model.device.g3.ShellyHTG3;
import it.usna.shellyscan.model.device.g3.ShellyI4G3;
import it.usna.shellyscan.model.device.g3.ShellyMini1G3;
import it.usna.shellyscan.model.device.g3.ShellyMini1PMG3;
import it.usna.shellyscan.model.device.g3.ShellyMiniPMG3;
import it.usna.shellyscan.model.device.g3.ShellyPlugMG3;
import it.usna.shellyscan.model.device.g3.ShellyPlugPMG3;
import it.usna.shellyscan.model.device.g3.ShellyPlugSG3;
import it.usna.shellyscan.model.device.g3.ShellyPlugSOutdoorG3;
import it.usna.shellyscan.model.device.g3.ShellyShutterG3;
import it.usna.shellyscan.model.device.g3.ShellyXMOD1;
import it.usna.shellyscan.model.device.g3.XT1;
import it.usna.shellyscan.model.device.g4.AbstractG4Device;
import it.usna.shellyscan.model.device.g4.LoquedGateway;
import it.usna.shellyscan.model.device.g4.Shelly0_10VPMG4;
import it.usna.shellyscan.model.device.g4.Shelly1G4;
import it.usna.shellyscan.model.device.g4.Shelly1LG4;
import it.usna.shellyscan.model.device.g4.Shelly1PMG4;
import it.usna.shellyscan.model.device.g4.Shelly2LG4;
import it.usna.shellyscan.model.device.g4.Shelly2PMG4;
import it.usna.shellyscan.model.device.g4.ShellyDimmerG4;
import it.usna.shellyscan.model.device.g4.ShellyEMG4;
import it.usna.shellyscan.model.device.g4.ShellyFloodG4;
import it.usna.shellyscan.model.device.g4.ShellyFloodSG4;
import it.usna.shellyscan.model.device.g4.ShellyG4Unmanaged;
import it.usna.shellyscan.model.device.g4.ShellyI4G4;
import it.usna.shellyscan.model.device.g4.ShellyIRController;
import it.usna.shellyscan.model.device.g4.ShellyMini1G4;
import it.usna.shellyscan.model.device.g4.ShellyMini1PMG4;
import it.usna.shellyscan.model.device.g4.ShellyMiniEMG4;
import it.usna.shellyscan.model.device.g4.ShellyNoluBars;
import it.usna.shellyscan.model.device.g4.ShellyNoluFloor;
import it.usna.shellyscan.model.device.g4.ShellyNoluHexo;
import it.usna.shellyscan.model.device.g4.ShellyNoluMosaic;
import it.usna.shellyscan.model.device.g4.ShellyNoluTrigon;
import it.usna.shellyscan.model.device.g4.ShellyPowerStrip4G;
import it.usna.shellyscan.model.device.g4.ShellyPresenceG4;
import it.usna.shellyscan.view.DialogAuthentication;
import tools.jackson.databind.JsonNode;

public class DevicesFactory {
	private DevicesFactory() {}

	private static final Logger LOG = LoggerFactory.getLogger(DevicesFactory.class);
	private static String lastUser;
	private static char[] lastP;
	private static boolean login = true;
	
	public static ShellyAbstractDevice create(HttpClient httpClient, WebSocketClient wsClient, final InetAddress address, int port, JsonNode info, String name) {
		final int gen = info.path("gen").intValue(0);
		if(gen == 0) { // gen1 (info.get("gen") == null)
			return createG1(httpClient, address, port, info, name);
		} else if(gen == 2) {
			return createG2(httpClient, wsClient, address, port, info, name);
		} else if(gen == 3) {
			return createG3(httpClient, wsClient, address, port, info, name);
		} else if(gen == 4) {
			return createG4(httpClient, wsClient, address, port, info, name);
		} else { // unknown gen
			return new ShellyGenericUnmanagedImpl(address, port, name, httpClient);
		}
	}

	public static ShellyAbstractDevice createWithError(HttpClient httpClient, final InetAddress address, int port, String name, Throwable e) {
		return new ShellyGenericUnmanagedImpl(address, port, name, httpClient, e);
	}

	private static AbstractG1Device createG1(HttpClient httpClient, final InetAddress address, int port, JsonNode info, String name) {
		AbstractG1Device d;
		try {
			final boolean auth = info.get("auth").asBoolean();
			if(auth) {
				synchronized (DevicesFactory.class) { // wait for this in order to authenticate next protected devices
					if((lastUser == null || lastP == null || LoginManagerG1.testBasicAuthentication(httpClient, address, port, lastUser, lastP, "/settings") != HttpStatus.OK_200) && login) {
						DialogAuthentication credentialsDlg = new DialogAuthentication(
								Main.LABELS.getString("dlgAuthTitle"),
								Main.LABELS.getString("labelUser"),
								Main.LABELS.getString("labelPassword"));
						credentialsDlg.setUser(lastUser == null ? "" : lastUser);
						credentialsDlg.setMessage(String.format(Main.LABELS.getString("dlgAuthMessage"), name));
						String user;
						do {
							credentialsDlg.setVisible(true);
							if((user = credentialsDlg.getUser()) != null) {
								setCredentials(user, credentialsDlg.getPassword().clone());
							}
							credentialsDlg.setMessage(String.format(Main.LABELS.getString("dlgAuthMessageError"), name));
						} while(user != null && LoginManagerG1.testBasicAuthentication(httpClient, address, port, lastUser, lastP, "/settings") != HttpStatus.OK_200);
						credentialsDlg.dispose();
					}
				}
				TimeUnit.MILLISECONDS.sleep(Devices.MULTI_QUERY_DELAY);
			}

			d = switch(info.get("type").asString()) {
				case Shelly1.ID -> new Shelly1(address, port, name);
				case Shelly1L.ID -> new Shelly1L(address, port, name);
				case Shelly1PM.ID -> new Shelly1PM(address, port, name);
				case Shelly2.ID -> new Shelly2(address, port, name);
				case Shelly25.ID -> new Shelly25(address, port, name);
				case ShellyDimmer.ID -> new ShellyDimmer(address, port, name);
				case ShellyDimmer2.ID -> new ShellyDimmer2(address, port, name);
				case ShellyDUORGB.ID -> new ShellyDUORGB(address, port, name);
				case ShellyDUO.ID -> new ShellyDUO(address, port, name);
				case ShellyBulb.ID -> new ShellyBulb(address, port, name);
				case ShellyRGBW2.ID -> new ShellyRGBW2(address, port, name);
				case ShellyEM.ID -> new ShellyEM(address, port, name);
				case Shelly3EM.ID -> new Shelly3EM(address, port, name);
				case ShellyI3.ID -> new ShellyI3(address, port, name);
				case Button1.ID -> new Button1(address, port, name);
				case ShellyPlugS.ID -> new ShellyPlugS(address, port, name);
				case ShellyPlug.ID -> new ShellyPlug(address, port, name);
				case ShellyPlugE.ID -> new ShellyPlugE(address, port, name);
				case ShellyPlugUS.ID -> new ShellyPlugUS(address, port, name);
				case ShellyUNI.ID -> new ShellyUNI(address, port, name);
				// Battery
				case ShellyDW.ID -> new ShellyDW(address, port, name);
				case ShellyDW2.ID -> new ShellyDW2(address, port, name);
				case ShellyFlood.ID -> new ShellyFlood(address, port, name);
				case ShellyHT.ID -> new ShellyHT(address, port, name);
				case ShellyMotion.ID -> new ShellyMotion(address, port, name);
				case ShellyMotion2.ID -> new ShellyMotion2(address, port, name);
				case ShellyTRV.ID -> new ShellyTRV(address, port, name);
				default -> new ShellyG1Unmanaged(address, port, name);
			};
		} catch(Exception e) { // really unexpected
			LOG.error("create", e);
			d = new ShellyG1Unmanaged(address, port, name, e);
		}
		try {
			d.init(httpClient, info);
		} catch(DeviceUnauthorizedException e) {
			// do nothing
		} catch(IOException e) {
			LOG.warn("create - init {}:{}", address, port, e);
		} catch(RuntimeException e) {
			LOG.error("create - init {}:{}", address, port, e);
		}
		return d;
	}

	private static AbstractG2Device createG2(HttpClient httpClient, WebSocketClient wsClient, final InetAddress address, int port, JsonNode info, String name) {
		AbstractG2Device d;
		char[] p = null;
		try {
			if(info.get("auth_en").booleanValue(false)) {
				p = digestAuthentication(httpClient, address, port, name);
			}
			d = switch(info.get("app").asString()) {
				// Plus
				case ShellyPlus1.ID -> new ShellyPlus1(address, port, name);
				case ShellyPlus1PM.ID -> new ShellyPlus1PM(address, port, name);
				case ShellyPlus2PM.ID -> new ShellyPlus2PM(address, port, name);
				case ShellyPlusi4.ID -> new ShellyPlusi4(address, port, name);
				case ShellyMini1.ID -> new ShellyMini1(address, port, name);
				case ShellyMini1PM.ID -> new ShellyMini1PM(address, port, name);
				case ShellyMiniPM.ID -> new ShellyMiniPM(address, port, name);
				case ShellyPlusPlugS.ID -> new ShellyPlusPlugS(address, port, name);
				case ShellyPlusPlugUK.ID -> new ShellyPlusPlugUK(address, port, name);
				case ShellyPlusPlugIT.ID -> new ShellyPlusPlugIT(address, port, name);
				case ShellyPlusPlugUS.ID -> new ShellyPlusPlugUS(address, port, name);
				case ShellyWallDimmer.ID -> new ShellyWallDimmer(address, port, name);
				case ShellyPlusRGBW.ID -> new ShellyPlusRGBW(address, port, name);
				case ShellyPlus0_10VDimmer.ID -> new ShellyPlus0_10VDimmer(address, port, name);
				case ShellyGateway.ID -> new ShellyGateway(address, port, name);
				case WallDisplay.ID -> new WallDisplay(address, port, name);
				case WallDisplayX2i.ID -> new WallDisplayX2i(address, port, name);
				case ShellyPlusUNI.ID -> new ShellyPlusUNI(address, port, name);
				// Plus - Battery operated
				case ShellyPlusHT.ID -> new ShellyPlusHT(address, port, name);
				case ShellyPlusSmoke.ID -> new ShellyPlusSmoke(address, port, name);
				// PRO
				case ShellyPro1PM.ID, ShellyPro1PM.ID_ADDON -> new ShellyPro1PM(address, port, name);
				case ShellyPro1.ID, ShellyPro1.ID_ADDON -> new ShellyPro1(address, port, name);
				case ShellyPro2PM.ID, ShellyPro2PM.ID_ADDON -> new ShellyPro2PM(address, port, name);
				case ShellyPro2.ID, ShellyPro2.ID_ADDON -> new ShellyPro2(address, port, name);
				case ShellyPro3.ID -> new ShellyPro3(address, port, name);
				case ShellyPro4PM.ID -> ShellyProDualCover.MODEL.equals(info.get("model").asString()) ? new ShellyProDualCover(address, port, name) : new ShellyPro4PM(address, port, name);
				case ShellyProDimmer1.ID, ShellyProDimmer1.ID_ADDON -> ShellyProDimmer2.MODEL.equals(info.get("model").asString()) ? new ShellyProDimmer2(address, port, name) : new ShellyProDimmer1(address, port, name);
				case ShellyProEM50.ID, ShellyProEM50.ID_ADDON -> new ShellyProEM50(address, port, name);
				case ShellyPro3EM.ID, ShellyPro3EM.ID_ADDON -> new ShellyPro3EM(address, port, name);
				case ShellyProRGBWW.ID -> new ShellyProRGBWW(address, port, name);
				case ShellyPro2CB.ID -> new ShellyPro2CB(address, port, name); // do not include; based on an obsolete prototype

				default -> new ShellyG2Unmanaged(address, port, name);
			};
		} catch(Exception e) { // really unexpected
			LOG.error("create", e);
			d = new ShellyG2Unmanaged(address, port, name, e);
		}
		try {
			d.init(httpClient, wsClient, info);
		} catch(DeviceUnauthorizedException e) {
			// do nothing
		} catch(IOException e) {
			LOG.warn("create - init {}:{}", address, port, e);
		} catch(RuntimeException e) {
			LOG.error("create - init {}:{}", address, port, e);
		}
		d.setPwd(p);
		return d;
	}
	
	private static AbstractG3Device createG3(HttpClient httpClient, WebSocketClient wsClient, final InetAddress address, int port, JsonNode info, String name) {
		AbstractG3Device d;
		char[] p = null;
		try {
			if(info.get("auth_en").booleanValue(false)) {
				p = digestAuthentication(httpClient, address, port, name);
			}
			d = switch(info.get("app").asString()) {
			case Shelly1G3.ID -> new Shelly1G3(address, port, name);
			case Shelly1PMG3.ID -> new Shelly1PMG3(address, port, name);
			case Shelly2PMG3.ID -> new Shelly2PMG3(address, port, name);
			case ShellyShutterG3.ID -> new ShellyShutterG3(address, port, name);
			case Shelly0_10VPMG3.ID -> new Shelly0_10VPMG3(address, port, name);
			case ShellyI4G3.ID -> new ShellyI4G3(address, port, name);
			case ShellyMini1G3.ID -> new ShellyMini1G3(address, port, name);
			case ShellyMini1PMG3.ID -> new ShellyMini1PMG3(address, port, name);
			case ShellyMiniPMG3.ID -> new ShellyMiniPMG3(address, port, name);
			case ShellyPlugSG3.ID -> new ShellyPlugSG3(address, port, name);
			case ShellyPlugPMG3.ID -> new ShellyPlugPMG3(address, port, name);
			case ShellyPlugMG3.ID -> new ShellyPlugMG3(address, port, name);
			case ShellyPlugSOutdoorG3.ID -> new ShellyPlugSOutdoorG3(address, port, name);
			case ShellyHTG3.ID -> new ShellyHTG3(address, port, name);
			case ShellyDimmerG3.ID -> new ShellyDimmerG3(address, port, name);
			case Shelly3EM63.ID -> new Shelly3EM63(address, port, name);
			case Shelly1LG3.ID -> new Shelly1LG3(address, port, name);
			case Shelly2LG3.ID -> new Shelly2LG3(address, port, name);
			case ShellyEMG3.ID -> new ShellyEMG3(address, port, name);
			case ShellyGatewayG3.ID -> new ShellyGatewayG3(address, port, name);
			case ShellyBulbDuoG3.ID -> new ShellyBulbDuoG3(address, port, name);
			case ShellyBulbRGBG3.ID -> new ShellyBulbRGBG3(address, port, name);
			case ShellyCamera.ID -> new ShellyCamera(address, port, name);
			// X
			case ShellyXMOD1.ID -> new ShellyXMOD1(address, port, name);
			// Powered by Shelly
			case XT1.ID -> {
				String type = info.path("svc0").path("type").asString(null);
				if(PbSXT1St1820.SVC0_TYPE.equals(type)) {
					yield new PbSXT1St1820(address, port, name);
				} else if(PbSXT1St802.SVC0_TYPE.equals(type)) {
					yield new PbSXT1St802(address, port, name);
				} else {
					yield new ShellyG3Unmanaged(address, port, name);
				}
			}
			case PbSOgemraySW40.ID -> new PbSOgemraySW40(address, port, name);

			default -> new ShellyG3Unmanaged(address, port, name);
			};
		} catch(Exception e) { // really unexpected
			LOG.error("create", e);
			d = new ShellyG3Unmanaged(address, port, name, e);
		}
		try {
			d.init(httpClient, wsClient, info);
		} catch(DeviceUnauthorizedException e) {
			// do nothing
		} catch(IOException e) {
			LOG.warn("create - init {}:{}", address, port, e);
		} catch(RuntimeException e) {
			LOG.error("create - init {}:{}", address, port, e);
		}
		d.setPwd(p);
		return d;
	}

	private static AbstractG4Device createG4(HttpClient httpClient, WebSocketClient wsClient, final InetAddress address, int port, JsonNode info, String name) {
		AbstractG4Device d;
		char[] p = null;
		try {
			if(info.get("auth_en").booleanValue(false)) {
				p = digestAuthentication(httpClient, address, port, name);
			}
			d = switch(info.get("model").asString()) {
			case Shelly1G4.MODEL -> new Shelly1G4(address, port, name);
			case Shelly1PMG4.MODEL -> new Shelly1PMG4(address, port, name);
			case Shelly2PMG4.MODEL -> new Shelly2PMG4(address, port, name);
			case ShellyMini1G4.MODEL -> new ShellyMini1G4(address, port, name);
			case ShellyMini1PMG4.MODEL -> new ShellyMini1PMG4(address, port, name);
			case ShellyMiniEMG4.MODEL -> new ShellyMiniEMG4(address, port, name);
			case ShellyDimmerG4.MODEL -> new ShellyDimmerG4(address, port, name);
			case Shelly0_10VPMG4.MODEL -> new Shelly0_10VPMG4(address, port, name);
			case ShellyPowerStrip4G.MODEL -> new ShellyPowerStrip4G(address, port, name);
			case ShellyEMG4.MODEL -> new ShellyEMG4(address, port, name);
			case Shelly1LG4.MODEL -> new Shelly1LG4(address, port, name);
			case Shelly2LG4.MODEL -> new Shelly2LG4(address, port, name);
			case ShellyPresenceG4.MODEL -> new ShellyPresenceG4(address, port, name);
			case ShellyI4G4.MODEL -> new ShellyI4G4(address, port, name);
			case LoquedGateway.MODEL -> new LoquedGateway(address, port, name);

			case ShellyIRController.MODEL -> new ShellyIRController(address, port, name);
			// Nolu
			case ShellyNoluFloor.MODEL -> new ShellyNoluFloor(address, port, name);
			case ShellyNoluMosaic.MODEL -> new ShellyNoluMosaic(address, port, name);
			case ShellyNoluHexo.MODEL -> new ShellyNoluHexo(address, port, name);
			case ShellyNoluTrigon.MODEL -> new ShellyNoluTrigon(address, port, name);
			case ShellyNoluBars.MODEL -> new ShellyNoluBars(address, port, name);
			// Battery operated
			case ShellyFloodSG4.MODEL -> new ShellyFloodSG4(address, port, name);
			case ShellyFloodG4.MODEL -> new ShellyFloodG4(address, port, name);
			// PRO

			default -> new ShellyG4Unmanaged(address, port, name);
			};
		} catch(Exception e) { // really unexpected
			LOG.error("create", e);
			d = new ShellyG4Unmanaged(address, port, name, e);
		}
		try {
			d.init(httpClient, wsClient, info);
		} catch(DeviceUnauthorizedException e) {
			// do nothing
		} catch(IOException e) {
			LOG.warn("create - init {}:{}", address, port, e);
		} catch(RuntimeException e) {
			LOG.error("create - init {}:{}", address, port, e);
		}
		d.setPwd(p);
		return d;
	}
	
	private static char[] digestAuthentication(HttpClient httpClient, final InetAddress address, int port, String hostname) throws InterruptedException {
		synchronized (DevicesFactory.class) { // wait for this in order to authenticate all subsequent
			int status = HttpStatus.UNAUTHORIZED_401;
			char[] p = lastP;
			if((lastP == null || (status = LoginManagerG2.testDigestAuthentication(httpClient, address, port, lastP, "/rpc/Shelly.GetStatus")) != HttpStatus.OK_200) && login) {
				DialogAuthentication credentialsDlg = new DialogAuthentication(
						Main.LABELS.getString("dlgAuthTitle"),
						null /*labelUser*/,
						Main.LABELS.getString("labelPassword"));
				credentialsDlg.setMessage(String.format(Main.LABELS.getString("dlgAuthMessage"), hostname));
				do {
					credentialsDlg.setVisible(true);
					if((p = credentialsDlg.getPassword()) != null) {
						p = p.clone(); // ... .clone(): DialogAuthentication clear password after dispose() call
					}
					credentialsDlg.setMessage(String.format(Main.LABELS.getString("dlgAuthMessageError"), hostname));
				} while(p != null && (status = LoginManagerG2.testDigestAuthentication(httpClient, address, port, p, /*hostname,*/ "/rpc/Shelly.GetStatus")) != HttpStatus.OK_200);
				credentialsDlg.dispose();
			}
			TimeUnit.MILLISECONDS.sleep(Devices.MULTI_QUERY_DELAY);
			if(status == HttpStatus.OK_200) {
				lastP = p;
				return p;
			} else {
				return null;
			}
		}
	}
	
	public static AbstractBTHomeDevice createBlu(AbstractG2Device parent, HttpClient httpClient, /*WebSocketClient wsClient,*/ JsonNode info, String key) {
		AbstractBTHomeDevice blu;
		try {
			if(key.startsWith(BTHomeDevice.DEVICE_KEY_PREFIX)) {
//				int model = info.path("attrs").path("model_id").asInt(-1);
				blu = new BTHomeDevice(parent, info/*, model*/, key.substring(13));
			} else if(key.startsWith(BluTRV.DEVICE_KEY_PREFIX)) {
				blu = new BluTRV(parent, info, key.substring(7));

			} else {
				blu = null;
			}
		} catch(Exception e) { // really unexpected
			LOG.error("createBlu", e);
			String index = key.substring(key.indexOf(':') + 1);
			blu = new ShellyBTHomeUnmanaged(parent, info, index, e);
		}
		try {
			blu.init(httpClient/*, wsClient*/);
		} catch (IOException e) {
			LOG.error("createBlu {} - init", key, e);
		} catch(RuntimeException e) {
			LOG.error("createBlu {} - init {}", key, parent.getAddressAndPort(), e);
		}
		return blu;
	}

	// default credentials
	public static void setCredentials(String user, char[] p) {
		synchronized (DevicesFactory.class) {
			lastUser = user;
			lastP = p;
		}
	}
	
	// ask credentials if default credentials do not exists or are wrong
	public static void askCredentials(boolean ask) {
		login = ask;
	}
}