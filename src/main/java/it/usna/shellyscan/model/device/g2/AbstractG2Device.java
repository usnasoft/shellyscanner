package it.usna.shellyscan.model.device.g2;

import java.io.FileOutputStream;
import java.io.IOException;
import java.net.InetAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import org.eclipse.jetty.client.Authentication;
import org.eclipse.jetty.client.AuthenticationStore;
import org.eclipse.jetty.client.ContentResponse;
import org.eclipse.jetty.client.DigestAuthentication;
import org.eclipse.jetty.client.HttpClient;
import org.eclipse.jetty.client.StringRequestContent;
import org.eclipse.jetty.http.HttpFields;
import org.eclipse.jetty.http.HttpStatus;
import org.eclipse.jetty.websocket.api.Callback;
import org.eclipse.jetty.websocket.api.Session;
import org.eclipse.jetty.websocket.client.WebSocketClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import it.usna.shellyscan.model.DeviceAPIException;
import it.usna.shellyscan.model.DeviceOfflineException;
import it.usna.shellyscan.model.DeviceUnauthorizedException;
import it.usna.shellyscan.model.Devices;
import it.usna.shellyscan.model.device.BatteryDeviceInterface;
import it.usna.shellyscan.model.device.InetAddressAndPort;
import it.usna.shellyscan.model.device.RestoreMsg;
import it.usna.shellyscan.model.device.RestoreUtil;
import it.usna.shellyscan.model.device.ShellyAbstractDevice;
import it.usna.shellyscan.model.device.g2.modules.DynamicComponents;
import it.usna.shellyscan.model.device.g2.modules.FirmwareManagerG2;
import it.usna.shellyscan.model.device.g2.modules.InputManagerG2;
import it.usna.shellyscan.model.device.g2.modules.KVS;
import it.usna.shellyscan.model.device.g2.modules.LoginManagerG2;
import it.usna.shellyscan.model.device.g2.modules.MQTTManagerG2;
import it.usna.shellyscan.model.device.g2.modules.RangeExtenderManager;
import it.usna.shellyscan.model.device.g2.modules.ScheduleManager;
import it.usna.shellyscan.model.device.g2.modules.Script;
import it.usna.shellyscan.model.device.g2.modules.SensorAddOn;
import it.usna.shellyscan.model.device.g2.modules.TimeAndLocationManagerG2;
import it.usna.shellyscan.model.device.g2.modules.WIFIManagerG2;
import it.usna.shellyscan.model.device.g2.modules.Webhooks;
import it.usna.shellyscan.model.device.modules.WallDisplayInterface;
import it.usna.shellyscan.model.device.modules.FirmwareManager;
import it.usna.shellyscan.model.device.modules.InputManager;
import it.usna.shellyscan.model.device.modules.LoginManager;
import it.usna.shellyscan.model.device.modules.WIFIManager;
import it.usna.shellyscan.model.device.modules.WIFIManager.Network;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.JsonNodeFactory;
import tools.jackson.databind.node.ObjectNode;

/**
 * Base abstract class for any gen2(+) Shelly device
 * @author usna
 */
public abstract class AbstractG2Device extends ShellyAbstractDevice {
	public static final int LOG_VERBOSE = 4;

	private static final Logger LOG = LoggerFactory.getLogger(AbstractG2Device.class);
	protected WebSocketClient wsClient;
	private boolean rangeExtenderEnabled;
	private char[] loginPwd = null;

	protected AbstractG2Device(InetAddress address, int port, String hostname) {
		super(new InetAddressAndPort(address, port), hostname);
	}

	public void init(HttpClient httpClient, WebSocketClient wsClient, JsonNode devInfo) throws IOException {
		this.httpClient = httpClient;
		this.wsClient = wsClient;
		init(devInfo);
	}

	protected void init(JsonNode devInfo) throws IOException {
		this.hostname = devInfo.get("id").asString("");
		this.mac = devInfo.get("mac").asString("").toUpperCase();

		fillSettings(getJSON("/rpc/Shelly.GetConfig"));
		fillStatus(getJSON("/rpc/Shelly.GetStatus"));
	}
	
	@Override
	public String getGeneration() {
		return "2";
	}
	
	public String getModelID() {
		return null;
	}

	public void setAuthentication(Authentication auth) {
		AuthenticationStore store = httpClient.getAuthenticationStore();
		Authentication ar = store.findAuthentication("Digest", URI.create(uriPrefix), DigestAuthentication.ANY_REALM);
		if(ar != null) {
			store.removeAuthentication(ar);
		}
		if(auth != null) {
			store.addAuthentication(auth);
		}
		loginPwd = null;
	}

	protected void fillSettings(JsonNode config) throws IOException {
		JsonNode sysNode = config.get("sys");
		this.name = sysNode.path("device").path("name").asString("");

		JsonNode udp;
		JsonNode debugNode = sysNode.path("debug");
		if(debugNode.path("websocket").path("enable").booleanValue(false)) {
			this.debugMode = LogMode.SOCKET;
		} else if(debugNode.path("mqtt").path("enable").booleanValue(false)) {
			this.debugMode = LogMode.MQTT;
		} else if((udp = debugNode.get("udp")) != null && udp.get("addr").isNull() == false) {  // no "udp" on wall display ???
			this.debugMode = LogMode.UDP;
		} else {
			this.debugMode = LogMode.NONE;
		}

		this.cloudEnabled = config.path("cloud").path("enable").booleanValue(false);
		this.mqttEnabled = config.path("mqtt").path("enable").booleanValue(false);
		this.rangeExtenderEnabled = config.get("wifi").path("ap").path("range_extender").path("enable").booleanValue(false); // no "ap" on wall display ???
	}

	protected void fillStatus(JsonNode status) throws IOException {
		this.cloudConnected = status.path("cloud").path("connected").booleanValue(false);
		JsonNode wifiNode = status.get("wifi");
		this.rssi = wifiNode.path("rssi").intValue(0);
		this.ssid = wifiNode.path("ssid").asString("");
		JsonNode sysNode = status.get("sys");
		this.uptime = sysNode.get("uptime").intValue(0);
		this.rebootRequired = sysNode.path("restart_required").booleanValue(false);
		this.mqttConnected = status.path("mqtt").path("connected").booleanValue(false);

		lastConnection = System.currentTimeMillis();
	}

	@Override
	public void refreshSettings() throws IOException {
		fillSettings(getJSON("/rpc/Shelly.GetConfig"));
	}

	@Override
	public void refreshStatus() throws IOException {
		fillStatus(getJSON("/rpc/Shelly.GetStatus"));
	}

	@Override
	public String[] getInfoRequests() {
		return new String[] {
				"/rpc/Shelly.GetDeviceInfo?ident=true", "/rpc/Shelly.GetConfig", "/rpc/Shelly.GetStatus", "/rpc/Shelly.CheckForUpdate", "/rpc/Schedule.List", "/rpc/Webhook.List",
				"/rpc/Script.List", "/rpc/WiFi.ListAPClients", "/rpc/KVS.GetMany", "/rpc/Shelly.GetComponents", "/rpc/BLE.CloudRelay.ListInfos"};
	}

	@Override
	public void reboot() throws IOException {
		getJSON("/rpc/Shelly.Reboot");
	}

	@Override
	public String setEcoMode(boolean eco) {
		return postCommand("Sys.SetConfig", "{\"config\":{\"device\":{\"eco_mode\":" + eco + "}}}");
	}

	@Override
	public boolean setDebugMode(LogMode mode, boolean enable) {
		if(mode == LogMode.SOCKET) {
			return postCommand("Sys.SetConfig", "{\"config\": {\"debug\":{\"websocket\":{\"enable\": " + (enable ? "true" : "false") + "}}}}") == null;
		} else if(mode == LogMode.MQTT) {
			return postCommand("Sys.SetConfig", "{\"config\": {\"debug\":{\"mqtt\":{\"enable\": " + (enable ? "true" : "false") + "}}}}") == null;
		} else if(mode == LogMode.NONE) {
			return postCommand("Sys.SetConfig", "{\"config\": {\"debug\":{\"websocket\":{\"enable\": false}, \"mqtt\":{\"enable\": false}, \"udp\":{\"addr\": null}}}}") == null;
		} else {
			return false;
		}
	}

	@Override
	public String setCloudEnabled(boolean enable) {
		String ret = postCommand("Cloud.SetConfig", "{\"config\":{\"enable\":" + enable + "}}");
		if(ret == null) {
			this.cloudEnabled = enable;
		}
		return ret;
	}

	public String setBLEEnabled(boolean enable) {
		return postCommand("BLE.SetConfig", "{\"config\":{\"enable\":" + enable + "}}");
	}

	public void setPwd(char[] p) {
		loginPwd = p;
	}

	@Override
	public boolean rebootRequired() {
		return rebootRequired; //return getJSON("/rpc/Sys.GetStatus").path("restart_required").asBoolean(false);
	}

	public boolean isExtender() {
		return rangeExtenderEnabled;
	}

	@Override
	public FirmwareManager getFWManager() {
		return new FirmwareManagerG2(this);
	}

	@Override
	public WIFIManager getWIFIManager(WIFIManager.Network net) throws IOException {
		return new WIFIManagerG2(this, net);
	}

	public RangeExtenderManager getRangeExtenderManager() throws IOException {
		return new RangeExtenderManager(this);
	}

	@Override
	public LoginManager getLoginManager() throws IOException {
		return new LoginManagerG2(this);
	}

	@Override
	public MQTTManagerG2 getMQTTManager() throws IOException {
		return new MQTTManagerG2(this);
	}
	
	@Override
	public TimeAndLocationManagerG2 getTimeAndLocationManager() throws IOException {
		return new TimeAndLocationManagerG2(this);
	}
	
	@Override
	public InputManager getInputManager() throws IOException {
		return new InputManagerG2(this);
	}

	public String postCommand(final String method, JsonNode payload) {
		try {
			return postCommand(method, jsonMapper.writeValueAsString(payload));
		} catch (JacksonException e) {
			return e.toString();
		}
	}

	/**
	 * return null if ok or error description in case of error
	 */
	public String postCommand(final String method, String payload) {
		try {
			final JsonNode resp = executeRPC(method, payload);
			JsonNode error;
			if((error = resp.get("error")) == null) { // {"id":1,"src":"shellyplusi4-xxx","result":{"restart_required":true}}
				rebootRequired = resp.path("result").path("restart_required").asBoolean(false);
//				if(rebootRequired) LOG.debug("reload: {} {}", method, payload);
				if(status == Status.NOT_LOOGGED) {
					return "Status-PROTECTED";
				} else if(status == Status.ERROR) {
					return "Status-ERROR";
				} else {
					return null;
				}
			} else {
				LOG.debug("API error: {}.{} - {}", method, payload, error);
				return error.path("message").asString("Generic error");
			}
		} catch(IOException e) {
			return "Status-OFFLINE";
		} catch(RuntimeException e) {
			return e.getMessage();
		}
	}

	@Override
	public JsonNode getJSON(final String command) throws IOException {
		JsonNode resp = super.getJSON(command);
		if(resp.has("code") && resp.has("message")) { // e.g.: {"code":-114,"message":"Method KVS.GetMany failed: No such component"}
			throw new DeviceAPIException(resp.get("code").intValue(0), resp.get("message").asString("Generic error"));
		}
		return resp;
	}

	public JsonNode getJSON(final String method, JsonNode payload) throws IOException {
		return getJSON(method, jsonMapper.writeValueAsString(payload));
	}

	public JsonNode getJSON(final String method, String payload) throws IOException {
		final JsonNode resp = executeRPC(method, payload);
		JsonNode result;
		if((result = resp.get("result")) != null) {
			return result;
		} else {
			throw new DeviceAPIException(resp.get("error"));
		}
	}

	private JsonNode executeRPC(final String method, String payload) throws IOException {
		ContentResponse response = null;
		try {
			response = httpClient.POST(uriPrefix + "/rpc")
					.body(new StringRequestContent("application/json", "{\"id\":1,\"method\":\"" + method + "\",\"params\":" + payload + "}", StandardCharsets.UTF_8))
					.send();
			int statusCode = response.getStatus();
			if(statusCode == HttpStatus.OK_200) {
				status = Status.ON_LINE;
			} else if(statusCode == HttpStatus.UNAUTHORIZED_401) {
				if(loginPwd != null) {
					JsonNode resp = jsonMapper.readTree(response.getContent());
					try {
						resp = jsonMapper.readTree(resp.path("message").asString()); // is a json formatted string (not a node)
					} catch(RuntimeException e) {
						resp = resp.path("message");
					}
					TimeUnit.MILLISECONDS.sleep(Devices.MULTI_QUERY_DELAY);
					return executeRPC(method, LoginManagerG2.getAuthNode(resp, loginPwd).toString(), payload);
				} else {
					status = Status.NOT_LOOGGED;
				}
			} else {
				status = Status.ERROR;
				LOG.debug("executeRPC - reponse code: {}", statusCode);
			}
			return jsonMapper.readTree(response.getContent());
		} catch(DeviceUnauthorizedException e) {
			status = Status.NOT_LOOGGED;
			return jsonMapper.readTree(response.getContent());
		} catch(InterruptedException | ExecutionException | TimeoutException | JacksonException e) {
			status = Status.OFF_LINE;
			throw new DeviceOfflineException(e);
		}
	}
	
	private JsonNode executeRPC(final String method, String auth, String payload) throws IOException {
		try {
			LOG.trace("executeRPC with authentication: {}", method);
			ContentResponse response = httpClient.POST(uriPrefix + "/rpc")
					.body(new StringRequestContent("application/json", "{\"id\":1,\"method\":\"" + method + "\",\"auth\":" + auth + ",\"params\":" + payload + "}", StandardCharsets.UTF_8))
					.send();
			int statusCode = response.getStatus();
			if(statusCode == HttpStatus.OK_200) {
				status = Status.ON_LINE;
			} else if(statusCode == HttpStatus.UNAUTHORIZED_401) {
				status = Status.NOT_LOOGGED;
			} else {
				status = Status.ERROR;
				LOG.debug("executeRPC - reponse code: {}", statusCode);
			}
			return jsonMapper.readTree(response.getContent());
		} catch(InterruptedException | ExecutionException | TimeoutException | RuntimeException e) {
			status = Status.OFF_LINE;
			throw new DeviceOfflineException(e);
		}
	}

	/**
	 * example: <code> {
	 *  "items" : [ {"key" : "key", "etag" : "xxxyyy", "value" : "{}"} ],
	 *  "offset" : 0, "total" : 1
	 * } </code>
	 * @param method - e.g. /rpc/KVS.GetMany
	 * @param arrayKey - e.g. items
	 * @return an Iterator&lt;JsonNode&gt; & Iterable&lt;JsonNode&gt; navigating through pages
	 * @throws IOException
	 */
	public JsonPageIterator getJSONIterator(final String method, final String arrayKey) throws IOException {
		return new JsonPageIterator(this, method, arrayKey);
	}
	
	/**
	 * to be used with "offset"; data will be merged on a single node (gen2+); prefer the use of it.usna.shellyscan.model.device.g2.JsonPageIterator instead
	 * @param call
	 * @param arrayKey
	 * @return a node with merged values
	 * @throws IOException
	 * @throws InterruptedException
	 * @see it.usna.shellyscan.model.device.g2.JsonPageIterator
	 */
	public JsonNode getPagedJson(final String call, final String arrayKey) throws IOException, InterruptedException {
		String req = call;
		int offset = 0;
		int tot = 0;
		JsonNode resp = getJSON(req);
		JsonNode arrayNode = resp.path(arrayKey);
		do {
			if(offset > 0) {
				TimeUnit.MILLISECONDS.sleep(Devices.MULTI_QUERY_DELAY);
				JsonNode fragment = getJSON(req);
				ArrayNode fragmentArrayNode = (ArrayNode)fragment.path(arrayKey);
				((ArrayNode)arrayNode).addAll(fragmentArrayNode);
			}
			JsonNode offsetNode;
			if((offsetNode = resp.get("offset")) != null && (tot = resp.path("total").intValue(0)) > 0) { // potentially needs multiple calls
				offset = offsetNode.intValue(0) + arrayNode.size();
				req = call + ((call.contains("?")) ? "&offset=" : "?offset=") + offset;
			}
		} while(tot > offset);
		return resp;
	}

	public CompletableFuture<Session> connectWebSocketClient(WebSocketDeviceListener listener) throws IOException, InterruptedException, ExecutionException {
		try {
			CompletableFuture<Session> s = wsClient.connect(listener, URI.create("ws://" + addressAndPort.getRepresentation() + "/rpc")); // this also do upgrade
			s.get().sendText("{\"id\":2, \"src\":\"S_Scanner\", \"method\":\"Shelly.GetDeviceInfo\"}", Callback.NOOP);
			return s;
		} catch(RuntimeException e) {
			LOG.warn("connectWebSocketClient", e);
			throw e;
		}
	}
	
	/**
	 * Кристиан Тодоров:
	 * When sending the challange request for the debug endpoint, you have to provide the same auth params, but as get paramethers in format
	 - auth.[paramName]=paramValue. For example about the username it will be auth.username=admin&auth.cnonce=…&auth.respose=...
	 */
	public Future<Session> connectWebSocketLogs(WebSocketDeviceListener listener) throws IOException {
		if(getLoginManager().isEnabled() && this instanceof WallDisplayInterface == false) {
			try {
				TimeUnit.MILLISECONDS.sleep(Devices.MULTI_QUERY_DELAY);
				var response = httpClient.GET("ws://" + addressAndPort.getRepresentation() + "/debug/log");
				HttpFields head = response.getHeaders();
				String auth = LoginManagerG2.getAuthString(head.getCSV("WWW-Authenticate", false), loginPwd);
				TimeUnit.MILLISECONDS.sleep(Devices.MULTI_QUERY_DELAY);
				return wsClient.connect(listener, URI.create("ws://" + addressAndPort.getRepresentation() + "/debug/log?" +  auth));
			} catch (InterruptedException | ExecutionException | TimeoutException | RuntimeException e) {
				LOG.error("connectWebSocketLogs protected connection", e);
				throw new DeviceUnauthorizedException();
			}
		} else {
			return wsClient.connect(listener, URI.create("ws://" + addressAndPort.getRepresentation() + "/debug/log"));
		}
	}

	@Override
	public boolean backup(final Path file) throws IOException {
		try(ZipOutputStream out = new ZipOutputStream(new FileOutputStream(file.toFile()), StandardCharsets.UTF_8)) {
			sectionToStream("/rpc/Shelly.GetDeviceInfo", "Shelly.GetDeviceInfo.json", out);
			TimeUnit.MILLISECONDS.sleep(Devices.MULTI_QUERY_DELAY);
			JsonNode config = sectionToStream("/rpc/Shelly.GetConfig", "Shelly.GetConfig.json", out);
			TimeUnit.MILLISECONDS.sleep(Devices.MULTI_QUERY_DELAY);
			try { // unmanaged battery device
				sectionToStream("/rpc/Schedule.List", "Schedule.List.json", out);
			} catch(Exception e) {}
			TimeUnit.MILLISECONDS.sleep(Devices.MULTI_QUERY_DELAY);
			sectionToStream("/rpc/Webhook.List", "Webhook.List.json", out);
			TimeUnit.MILLISECONDS.sleep(Devices.MULTI_QUERY_DELAY);
			try {
				sectionToStream("/rpc/KVS.GetMany", "items", "KVS.GetMany.json", out);
			} catch(Exception e) {/* some model do not support KVS */}
			TimeUnit.MILLISECONDS.sleep(Devices.MULTI_QUERY_DELAY);
			JsonNode scripts = null;
			try {
				scripts = sectionToStream("/rpc/Script.List", "Script.List.json", out);
			} catch(Exception e) {/* some model do not support Scripts */}
			TimeUnit.MILLISECONDS.sleep(Devices.MULTI_QUERY_DELAY);
//			try { // Virtual components (PRO & gen3+)
				sectionToStream("/rpc/Shelly.GetComponents?dynamic_only=true", "components", "Shelly.GetComponents.json", out);
//			} catch(Exception e) {}
			TimeUnit.MILLISECONDS.sleep(Devices.MULTI_QUERY_DELAY);
			String addon = config.get("sys").get("device").path("addon_type").asString(null);
			if(SensorAddOn.ADDON_TYPE.equals(addon)) {
				sectionToStream("/rpc/SensorAddon.GetPeripherals", SensorAddOn.BACKUP_SECTION, out);
				TimeUnit.MILLISECONDS.sleep(Devices.MULTI_QUERY_DELAY);
			}
			// Scripts
			if(scripts != null) {
				for(Script script: Script.list(this, scripts)) {
					try {
						ZipEntry entry = new ZipEntry(script.getName() + ".mjs");
						out.putNextEntry(entry);
						out.write(script.getCode().getBytes(StandardCharsets.UTF_8)/*code, 0, code.length*/);
					} catch(IOException e) {
						LOG.error("backup script {}", script.getName(), e);
					}
					TimeUnit.MILLISECONDS.sleep(Devices.MULTI_QUERY_DELAY);
				}
			}
			try { // Device specific
				backup(out);
			} catch(Exception e) {
				LOG.error("backup specific", e);
			}
		} catch(InterruptedException e) {
			LOG.error("backup", e);
		}
		return true;
	}
	
	/** implement for devices that need additional information */
	protected void backup(ZipOutputStream fs) throws IOException, InterruptedException {}

	@Override
	public Map<RestoreMsg, Object> restoreCheck(Map<String, JsonNode> backupJsons) throws IOException {
		EnumMap<RestoreMsg, Object> res = new EnumMap<>(RestoreMsg.class);
		try {
			JsonNode devInfo = backupJsons.get("Shelly.GetDeviceInfo.json");
			if(devInfo == null || RestoreUtil.compatibleModels(devInfo, this) == false) {
				res.put(RestoreMsg.ERR_RESTORE_MODEL, null);
			} else {
				JsonNode config = backupJsons.get("Shelly.GetConfig.json");
				boolean sameDevice = devInfo.get("mac").asString("").toUpperCase().equals(this.mac);
				if(sameDevice == false) {
					res.put(RestoreMsg.PRE_QUESTION_RESTORE_HOST, devInfo.get("id").asString(""));
				}
				DynamicComponents.restoreCheck(this, backupJsons, res);
				if(devInfo.path("auth_en").asBoolean()) {
					res.put(RestoreMsg.RESTORE_LOGIN, LoginManagerG2.LOGIN_USER);
				}
				Network currentConnection = WIFIManagerG2.currentConnection(this);
				if(currentConnection != Network.UNKNOWN) {
					JsonNode wifi = config.at("/wifi/sta");
					if(wifi.path("enable").asBoolean() && (sameDevice || wifi.path("ipv4mode").asString("").equals("dhcp")) && currentConnection != Network.PRIMARY) {
						if(wifi.path("is_open").asBoolean() == false) {
							res.put(RestoreMsg.RESTORE_WI_FI1, wifi.path("ssid").asString(""));
						}
					}
					JsonNode wifi2 = config.at("/wifi/sta1");
					if(wifi2.isMissingNode() == false && wifi2.path("enable").asBoolean() && (sameDevice || wifi2.path("ipv4mode").asString("").equals("dhcp")) && currentConnection != Network.SECONDARY) {
						if(wifi2.path("is_open").asBoolean() == false) {
							res.put(RestoreMsg.RESTORE_WI_FI2, wifi2.path("ssid").asString(""));
						}
					}
					JsonNode wifiAP = config.at("/wifi/ap");
					if(wifiAP.isMissingNode() == false && wifiAP.path("enable").asBoolean() && currentConnection != Network.AP) {
						if(wifiAP.path("is_open").asBoolean() == false) {
							res.put(RestoreMsg.RESTORE_WI_FI_AP, wifiAP.path("ssid").asString(""));
						}
					}
				}
				JsonNode mqtt = config.path("mqtt");
				if(mqtt.isMissingNode() == false && mqtt.path("enable").asBoolean(false) && mqtt.path("user").asString("").isEmpty() == false) {
					res.put(RestoreMsg.RESTORE_MQTT, mqtt.path("user").asString(""));
				}
				JsonNode storedScripts = backupJsons.get("Script.List.json");
				if(storedScripts != null && storedScripts.path("scripts").size() > 0) {
					List<Script> existingScripts = Script.list(this);
					List<String> scriptsEnabledByDefault = new ArrayList<>();
					List<String> scriptsWithSameName = new ArrayList<>();
					List<String> existingScriptsNames = existingScripts.stream().map(Script::getName).toList();
					for(JsonNode jsonScript: storedScripts.get("scripts")) {
						if(existingScriptsNames.contains(jsonScript.get("name").asString("")))
							scriptsWithSameName.add(jsonScript.get("name").asString(""));
						if(jsonScript.get("enable").asBoolean())
							scriptsEnabledByDefault.add(jsonScript.get("name").asString(""));
					}
					if(scriptsWithSameName.isEmpty() == false) {
						res.put(RestoreMsg.QUESTION_RESTORE_SCRIPTS_OVERRIDE, String.join(", ", scriptsWithSameName));
					}
					if(scriptsEnabledByDefault.isEmpty() == false) {
						res.put(RestoreMsg.QUESTION_RESTORE_SCRIPTS_ENABLE_LIKE_BACKED_UP, String.join(", ", scriptsEnabledByDefault));
					}
				}
				// device specific
				restoreCheck(backupJsons, res);
			}
		} catch(RuntimeException e) {
			LOG.error("restoreCheck", e);
			res.put(RestoreMsg.ERR_RESTORE_MODEL, null);
		}
		return res;
	}

	/** device specific */
	protected void restoreCheck(Map<String, JsonNode> backupJsons, Map<RestoreMsg, Object> resp) throws IOException {}

	@Override
	public List<String> restore(Map<String, JsonNode> backupJsons, Map<RestoreMsg, String> userPref) throws IOException {
		final ArrayList<String> errors = new ArrayList<>();
		try {
			final long delay = this instanceof BatteryDeviceInterface ? (Devices.MULTI_QUERY_DELAY / 2) : Devices.MULTI_QUERY_DELAY;

			JsonNode config = backupJsons.get("Shelly.GetConfig.json");
			errors.add("->r_step:specific");
			restore(backupJsons, errors);
			if(status == Status.OFF_LINE) {
				return errors.isEmpty() == false ? errors : List.of(RestoreMsg.ERR_UNKNOWN.toString());
			}

			errors.add("->r_step:DynamicComponents");
			DynamicComponents.restore(this, backupJsons, errors); // only devices with same (existing) addr are restored; if a device is no more present, related  webooks will signal error(s)
			
			errors.add("->r_step:restoreCommonConfig");
			restoreCommonConfig(config, delay, userPref, errors);

			errors.add("->r_step:Scheduler");
			ScheduleManager.restore(this, backupJsons, delay, errors);

			errors.add("->r_step:Script");
			if(userPref.containsKey(RestoreMsg.QUESTION_RESTORE_SCRIPTS_SKIP) == false) {
				Script.restoreAll(this, backupJsons, delay, userPref.containsKey(RestoreMsg.QUESTION_RESTORE_SCRIPTS_OVERRIDE), userPref.containsKey(RestoreMsg.QUESTION_RESTORE_SCRIPTS_ENABLE_LIKE_BACKED_UP), errors);
			}

			errors.add("->r_step:KVS");
			JsonNode kvs = backupJsons.get("KVS.GetMany.json");
			if(kvs != null) {
				try {
					TimeUnit.MILLISECONDS.sleep(delay); // new KVS(,,,)
					KVS kvStore = new KVS(this);
					kvStore.restoreKVS(kvs, errors);
				} catch(Exception e) {}
			}
			
			errors.add("->r_step:Webhooks");
			Webhooks.restore(this, backupJsons.get("Webhook.List.json"), delay, errors);

			errors.add("->r_step:WIFIManagerG2");
			TimeUnit.MILLISECONDS.sleep(delay);
			Network currentConnection = WIFIManagerG2.currentConnection(this);
			if(currentConnection != Network.UNKNOWN) {
				JsonNode wifi2 = config.at("/wifi/sta1");
				if(wifi2.isMissingNode() == false && (userPref.containsKey(RestoreMsg.RESTORE_WI_FI2) || wifi2.path("is_open").asBoolean() || wifi2.path("enable").asBoolean() == false) && currentConnection != Network.SECONDARY) {
					TimeUnit.MILLISECONDS.sleep(delay);
					WIFIManagerG2 wm = new WIFIManagerG2(this, Network.SECONDARY, true);
					errors.add(wm.restore(wifi2, userPref.get(RestoreMsg.RESTORE_WI_FI2)));
				}
				JsonNode wifi = config.at("/wifi/sta");
				if((userPref.containsKey(RestoreMsg.RESTORE_WI_FI1) || wifi.path("is_open").asBoolean() || wifi.path("enable").asBoolean() == false) && currentConnection != Network.PRIMARY) {
					TimeUnit.MILLISECONDS.sleep(delay);
					WIFIManagerG2 wm = new WIFIManagerG2(this, Network.PRIMARY, true);
					errors.add(wm.restore(wifi, userPref.get(RestoreMsg.RESTORE_WI_FI1)));
				}
				
				TimeUnit.MILLISECONDS.sleep(delay);
				JsonNode apNode = config.at("/wifi/ap"); // e.g. wall display -> isMissingNode()
				if(currentConnection != Network.AP && apNode.isMissingNode() == false &&
						(userPref.containsKey(RestoreMsg.RESTORE_WI_FI_AP) || apNode.path("is_open").asBoolean() || apNode.path("enable").asBoolean() == false)) {
					errors.add(WIFIManagerG2.restoreAP_roam(this, config.get("wifi"), userPref.get(RestoreMsg.RESTORE_WI_FI_AP)));
				} else {
					errors.add(WIFIManagerG2.restoreRoam(this, config.get("wifi"))); // WIFIManagerG2.restoreAP_roam(...) also restore roam parameters
				}
			}
			
			errors.add("->r_step:LoginManagerG2");
			TimeUnit.MILLISECONDS.sleep(delay);
			LoginManagerG2 lm = new LoginManagerG2(this, true);
			if(userPref.containsKey(RestoreMsg.RESTORE_LOGIN)) {
				TimeUnit.MILLISECONDS.sleep(delay);
				errors.add(lm.set(null, userPref.get(RestoreMsg.RESTORE_LOGIN).toCharArray()));
			} else if(backupJsons.get("Shelly.GetDeviceInfo.json").path("auth_en").asBoolean() == false) {
				TimeUnit.MILLISECONDS.sleep(delay);
				errors.add(lm.disable());
			}
		} catch(RuntimeException | InterruptedException e) {
			LOG.error("restore - RuntimeException", e);
			errors.add(RestoreMsg.ERR_UNKNOWN.toString());
		}
		return errors;
	}

	// Shelly.GetConfig.json
	protected void restoreCommonConfig(JsonNode config, final long delay, Map<RestoreMsg, String> userPref, List<String> errors) throws InterruptedException {
		ObjectNode outConfig = JsonNodeFactory.instance.objectNode();

		// BLE.SetConfig
		outConfig.set("config", config.get("ble")/*.deepCopy()*/);
		TimeUnit.MILLISECONDS.sleep(delay);
		errors.add(postCommand("BLE.SetConfig", outConfig));

		// Cloud.SetConfig
		outConfig.putObject("config").put("enable", config.at("/cloud/enable").asBoolean());
		TimeUnit.MILLISECONDS.sleep(delay);
		errors.add(postCommand("Cloud.SetConfig", outConfig));

		JsonNode modbus = config.get("modbus");
		if(modbus != null && modbus.has("enable")) {
			outConfig.putObject("config").put("enable", modbus.get("enable").asBoolean());
			TimeUnit.MILLISECONDS.sleep(delay);
			errors.add(postCommand("Modbus.SetConfig", outConfig));
		}

		// Sys.SetConfig
		JsonNode sys = config.get("sys");
		ObjectNode outDevice = (ObjectNode)sys.get("device")/*.deepCopy()*/;
		outDevice.remove("mac");
		outDevice.remove("fw_id");
		outDevice.remove("addon_type");
		outDevice.remove("profile");
		ObjectNode configNode = outConfig.putObject("config");
		configNode.set("device", outDevice).set("sntp", sys.get("sntp")).set("sntp", sys.get("sntp")).set("debug", sys.get("debug"));
		JsonNode iuData = sys.get("ui_data");
		if(iuData != null) {
			((ObjectNode)iuData).remove("device_revision");
			configNode.set("ui_data", iuData);
		}
		JsonNode rpcudpData = sys.get("rpc_udp");
		if(rpcudpData != null) {
			configNode.set("rpc_udp", rpcudpData);
		}
		TimeUnit.MILLISECONDS.sleep(delay);
		errors.add(postCommand("Sys.SetConfig", outConfig));

		JsonNode matter = config.get("matter"); // some gen3 & gen4+
		if(matter != null) {
			outConfig.set("config", matter/*.deepCopy()*/);
			TimeUnit.MILLISECONDS.sleep(delay);
			errors.add(postCommand("Matter.SetConfig", outConfig));
		}
		
		JsonNode zigbee = config.get("zigbee"); // gen4+
		if(zigbee != null) {
			outConfig.set("config", zigbee/*.deepCopy()*/);
			TimeUnit.MILLISECONDS.sleep(delay);
//			errors.add(postCommand("Zigbee.SetConfig", outConfig));
		}
		
		final JsonNode mqtt = config.path("mqtt");
		if(mqtt.isMissingNode() == false && userPref.containsKey(RestoreMsg.RESTORE_MQTT) || mqtt.path("enable").asBoolean() == false || mqtt.path("user").asString("").isEmpty()) {
			TimeUnit.MILLISECONDS.sleep(delay);
			errors.add(MQTTManagerG2.restore(this, mqtt, userPref.get(RestoreMsg.RESTORE_MQTT)));
		}
	}
	
	// to be used with "offset"; data will be merged on a single file (gen2+)
	public void sectionToStream(final String section, final String arrayKey, final String entryName, ZipOutputStream out) throws IOException {
		try {
			ZipEntry entry = new ZipEntry(entryName);
			out.putNextEntry(entry);
			JsonNode resp = getPagedJson(section, arrayKey);
			jsonMapper.writer().writeValue(out, resp);
		} catch (InterruptedException e) {
			LOG.debug("sectionToStream {}-{}", section, arrayKey, e);
			throw new DeviceOfflineException(e);
		}
	}

	/** device specific */
	protected abstract void restore(Map<String, JsonNode> backupJsons, List<String> errors) throws IOException, InterruptedException;
} // 477 - 474 - 525 - 568 - 637 - 695 - 686 - 726