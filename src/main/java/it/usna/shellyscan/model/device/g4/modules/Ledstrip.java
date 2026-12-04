package it.usna.shellyscan.model.device.g4.modules;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import it.usna.shellyscan.model.Devices;
import it.usna.shellyscan.model.device.RestoreUtil;
import it.usna.shellyscan.model.device.g4.AbstractG4Device;
import it.usna.shellyscan.model.device.modules.WhiteInterface;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.JsonNodeFactory;

/**
 * Ledstrip model
 */
public class Ledstrip implements WhiteInterface {
	private final AbstractG4Device parent;
	private static final int INDEX = 0;
	private String name;
	private boolean isOn;
	private int brightness;
	private String effect;
	private int red; // 0..255
	private int green; // 0..255
	private int blue; // 0..255
	private int bgRed; // 0..255
	private int bgGreen; // 0..255
	private int bgBlue; // 0..255
	private int speed; // 0..100
	private int intensity; // 0..100
	private boolean reverse;
	
	private ArrayNode allEffects = null;
	private ArrayNode allPalettes = null;
	private String palette;
//	private String source;
	
	public Ledstrip(AbstractG4Device parent) {
		this.parent = parent;
	}
	
	public void fillSettings(JsonNode configuration) {
		name = configuration.get("name").asString("");
	}

	public void fillStatus(JsonNode stripStatus) { // Ralay
		isOn = stripStatus.get("on").booleanValue(false);
		brightness = stripStatus.get("brightness").intValue(0);
		effect = stripStatus.get("effect").stringValue(null);

		final JsonNode rgbNode = stripStatus.get("rgb");
		if(rgbNode != null) {
			red = rgbNode.get(0).asInt();
			green = rgbNode.get(1).asInt();
			blue = rgbNode.get(2).asInt();
		}
		final JsonNode rgbBGNode = stripStatus.get("bg_rgb");
		if(rgbBGNode != null) {
			bgRed = rgbBGNode.get(0).asInt();
			bgGreen = rgbBGNode.get(1).asInt();
			bgBlue = rgbBGNode.get(2).asInt();
		}
		intensity = stripStatus.path("intensity").intValue(0);
		speed = stripStatus.path("speed").intValue(0);
		reverse = stripStatus.path("reverse").booleanValue(false);
		palette = stripStatus.path("palette").stringValue("");
		
		//source = stripStatus.get("source").asString("-");
	}
	
	@Override
	public boolean toggle() throws IOException {
		change(! isOn);
		return isOn;
	}
	
	@Override
	public void change(boolean on) throws IOException {
		parent.getJSON("/rpc/LedStrip.Set?id=" + INDEX + "&on=" + on);
		isOn = on;
//		source = Devices.SCANNER_AGENT;
	}
	
	@Override
	public boolean isOn() {
		return isOn;
	}
	
	@Override
	public void setBrightness(int b) throws IOException {
		parent.getJSON("/rpc/LedStrip.Set?id=" + INDEX + "&brightness=" + b);
		brightness = b;
	}
	
	public int getBrightness() {
		return brightness;
	}
	
	public String getEffect() {
		return effect;
	}

	public void setEffect(String key) throws IOException {
		parent.getJSON("/rpc/LedStrip.Set?id=" + INDEX + "&effect=" + key);
		try { TimeUnit.MILLISECONDS.sleep(Devices.MULTI_QUERY_DELAY); } catch (InterruptedException e) {}
		fillStatus(parent.getJSON("/rpc/LedStrip.GetStatus?id=" + INDEX)); // new parameters
		//or parent.postCommand("LedStrip.Set", "{\"id\":" + INDEX + ", \"effect\":\"" + key + "\"}");
	}
	
	public int getRed() {
		return red;
	}

	public int getGreen() {
		return green;
	}

	public int getBlue() {
		return blue;
	}

	public void setColor(int r, int g, int b) throws IOException {
		parent.getJSON("/rpc/LedStrip.Set?id=" + INDEX + "&rgb=[" + r + "," + g + "," + b + "]");
		red = r;
		green = g;
		blue = b;
	}
	
	public int getBGRed() {
		return bgRed;
	}

	public int getBGGreen() {
		return bgGreen;
	}

	public int getBGBlue() {
		return bgBlue;
	}

	public void setBGColor(int r, int g, int b) throws IOException {
		parent.getJSON("/rpc/LedStrip.Set?id=" + INDEX + "&bg_rgb=[" + r + "," + g + "," + b + "]");
		bgRed = r;
		bgGreen = g;
		bgBlue = b;
	}

	public int getSpeed() {
		return speed;
	}
	
	public void setSpeed(int speed) throws IOException {
		parent.getJSON("/rpc/LedStrip.Set?id=" + INDEX + "&speed=" + speed);
		this.speed = speed;
	}
	
	public int getIntensity() {
		return intensity;
	}
	
	public void setIntensity(int i) throws IOException {
		parent.getJSON("/rpc/LedStrip.Set?id=" + INDEX + "&intensity=" + i);
		this.intensity = i;
	}
	
	public boolean getReverse() {
		return reverse;
	}
	
	public void setReverse(boolean r) throws IOException {
		parent.getJSON("/rpc/LedStrip.Set?id=" + INDEX + "&reverse=" + r);
		this.reverse = r;
	}
	
	public String getPalette() {
		return palette;
	}

	public void setPalette(String key) throws IOException {
		parent.getJSON("/rpc/LedStrip.Set?id=" + INDEX + "&palette=" + key);
	}
	
	public List<String> listActiveEffects() {
		try {
			ArrayList<String> list = new ArrayList<>();
			parent.getJSON("/rpc/LedStrip.GetConfig?id=" + INDEX).path("effects").forEach(node -> list.add(node.stringValue(null)));
			return list;
		} catch (/*IO*/Exception e) {
			return List.of();
		}
	}
	
	public ArrayNode listEAllffectsDef() {
		if(allEffects == null) {
			try {
				return (allEffects = parent.getPagedJson("/rpc/LedStrip.ListAllEffects?id=" + INDEX, "effects").path("effects").asArray());
			} catch (/*IO*/Exception e) {
				return JsonNodeFactory.instance.arrayNode();
			}
		} else {
			return allEffects;
		}
	}
	
	public ArrayNode listAllPalettes() {
		if(allPalettes == null) {
			try {
				return (allPalettes = parent.getJSON("/rpc/LedStrip.ListAllPalettes?id=" + INDEX).path("palettes").asArray());
			} catch (/*IO*/Exception e) {
				return JsonNodeFactory.instance.arrayNode();
			}
		} else {
			return allPalettes;
		}
	}

	@Override
	public String getLabel() {
		return (name == null || name.isEmpty()) ? parent.getName() : name;
	}

	@Override
	public boolean isInputOn() {
		return false;
	}

	@Override
	public int getMinBrightness() {
		return 0;
	}
	
	public String restore(JsonNode config) {
		return parent.postCommand("LedStrip.SetConfig", RestoreUtil.createIndexedRestoreNode(config, "ledstrip", INDEX));
	}
	
	@Override
	public String toString() {
		return getLabel() + ":" + brightness + (isOn ? "-ON" : "-OFF");
	}
}

/*
    "LedStrip.ListAllPalettes",
    "LedStrip.Toggle",
    "LedStrip.NextEffect",
    "LedStrip.RemoveEffect",
    "LedStrip.AddEffect",
    "LedStrip.ListAllEffects",
    "LedStrip.ResetEffect",
    "LedStrip.Set",
    "LedStrip.SetConfig",
    "LedStrip.GetConfig",
    "LedStrip.GetStatus",
*/

/*
controls:
Brightness - % (all)
rgb - Main color
bg_rgb - Background
speed - %
intensity - %
reverse - boolean
palette - LedStrip.ListAllPalettes - non trovo dove leggere eventuale rgb (es.: monochrome)

    {
      "key": "complementary",
      "name": "Complementary",
      "colors": [
        "#5F4800",
        "#5D5745",
        "#023CFC",
        "#8CA6FF",
        "#D0DAFF"
      ],
      "controls": [
        "rgb"
      ]
    }
*/