package it.usna.shellyscan.view.lightsEditor;

import static it.usna.shellyscan.Main.LABELS;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.ListCellRenderer;
import javax.swing.SwingConstants;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import it.usna.shellyscan.Main;
import it.usna.shellyscan.controller.UsnaToggleAction;
import it.usna.shellyscan.model.Devices;
import it.usna.shellyscan.model.device.g4.modules.Ledstrip;
import it.usna.shellyscan.view.util.Msg;
import it.usna.swing.BusyCursor;
import it.usna.swing.VerticalFlowLayout;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.ArrayNode;

public class LedstripPanel extends LightPanel {
	private static final Logger LOG = LoggerFactory.getLogger(LedstripPanel.class);
	private static final long serialVersionUID = 1L;
	private final Ledstrip light;
	private final UsnaToggleAction switchAction;
	private final JComboBox<EffectDescription> effectsCombo;
	private ArrayList<AdjustableControl> panels = new ArrayList<>();
	
	public LedstripPanel(final Ledstrip ledStrip) {
		super(new BorderLayout(20, 8));
		this.light = ledStrip;
		setBorder(BorderFactory.createEmptyBorder(6, 8, 12, 8));

		final List<String> activeEffects = ledStrip.listActiveEffects();
		try { TimeUnit.MILLISECONDS.sleep(Devices.MULTI_QUERY_DELAY); } catch (InterruptedException e) {}
		EffectDescription[] installedEffects = ledStrip.listEAllffectsDef().valueStream().map(effect -> {
			JsonNode ctrls = effect.path("controls");
			boolean sound = false;
			for(JsonNode ctrl: ctrls) {
				if("audio".equals(ctrl.stringValue(null))) {
					sound = true;
				}
			}
			String key = effect.get("key").asString();
			return new EffectDescription(key, effect.get("name").asString(), sound, activeEffects.contains(key));
		}).sorted().toArray(EffectDescription[]::new);
		
		JPanel controlPanel = new JPanel(new VerticalFlowLayout(VerticalFlowLayout.VAlign.TOP, VerticalFlowLayout.HAlign.CENTER, 0, 0));
		controlPanel.setOpaque(false);
		add(controlPanel, BorderLayout.CENTER);
		
		effectsCombo = new JComboBox<EffectDescription>(installedEffects);
		effectsCombo.setSelectedItem(new EffectDescription(light.getEffect()));
		effectsCombo.addActionListener(e -> {
			try (var res = new BusyCursor(LedstripPanel.this)) {
				String key = ((EffectDescription)effectsCombo.getSelectedItem()).key;
				light.setEffect(key);
				controlPanel.removeAll();
				setEffect(key, controlPanel);
			} catch (IOException e1) {
				LOG.error("effect", e1);
				Msg.errorMsg(this, e1);
			}
		});
		effectsCombo.setRenderer(new ListCellRenderer<EffectDescription>() {
		    private final ListCellRenderer<? super EffectDescription> defaultRenderer = effectsCombo.getRenderer();
		    private final ImageIcon musicIcon = new ImageIcon(LedstripPanel.class.getResource("/images/music_grey.png"));
		    private final ImageIcon noMusicIcon = new ImageIcon(LedstripPanel.class.getResource("/images/invisible16x1.png"));

		    @Override
		    public Component getListCellRendererComponent(JList<? extends EffectDescription> list, EffectDescription value, int index, boolean isSelected, boolean cellHasFocus) {
		    	Component c = defaultRenderer.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
		    	if(c instanceof JLabel label) {
		    		label.setIcon(value.sound ? musicIcon : noMusicIcon);
		    		if(value.active && isSelected == false) {
		    			label.setBackground(Main.TAB_LINE2_COLOR);
		    		}
		    	}
		    	return c;
		    }
		});
		add(effectsCombo, BorderLayout.NORTH);

		switchAction = new UsnaToggleAction(null, "/images/Standby24.png", "/images/StandbyOn24.png", e -> {
			try {
				ledStrip.toggle();
				adjust();
			} catch (IOException e1) {
				LOG.error("toggle", e1);
			}
		});
		
		JPanel switchButtonPanel = new JPanel(new VerticalFlowLayout(VerticalFlowLayout.VAlign.TOP, VerticalFlowLayout.HAlign.LEFT, 0, 0));
		JButton switchButton = new JButton(switchAction);
		switchButton.setContentAreaFilled(false);
		switchButton.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
		switchButtonPanel.setOpaque(false);
		switchButtonPanel.add(switchButton);
		add(switchButtonPanel, BorderLayout.EAST);

		setEffect(light.getEffect(), controlPanel);
	}
	
	private void setEffect(String key, JPanel controlPanel) {
		JsonNode effectDef = getEffectDefinition(key);
		SliderPanel brightness = new SliderPanel(light.getMinBrightness(), light.getMaxBrightness(), () -> light.getBrightness(), "%", LABELS.getString("labelBrightness"), val -> {
			try {
				light.setBrightness(val);
			} catch(Exception e) {}
			adjust();
		});
		panels.add(brightness);
		controlPanel.add(brightness);

		effectDef.path("controls").forEach(c -> {
			String thisControl = c.stringValue(null);
			if("speed".equals(thisControl)) {
				SliderPanel slider = new SliderPanel(0, 100, () -> light.getSpeed(), "%", LABELS.getString("labelSpeed"), val -> {
					try {
						light.setSpeed(val);
					} catch(Exception e) {}
					adjust();
				});
				panels.add(slider);
				controlPanel.add(slider);
			} else if("rgb".equals(thisControl)) {
				JLabel l = new JLabel(LABELS.getString("labelMainColor"));
				l.setBorder(BorderFactory.createEmptyBorder(2, 0, 5, 0));
				controlPanel.add(l, VerticalFlowLayout.HAlign.LEFT);
				
				ColorsPanel colorButtonsAndpreviw = new ColorsPanel(() -> new Color(light.getRed(), light.getGreen(), light.getBlue()), color -> {
					try {
						light.setColor(color.getRed(), color.getGreen(), color.getBlue());
					} catch (IOException e) {}
					adjust();
				});

				SliderPanel sliderRed = new SliderPanel(0, 255, () -> light.getRed(), "", LABELS.getString("labelRed"), val -> {
					try {
						light.setColor(val, light.getGreen(), light.getBlue());
					} catch(Exception e) {}
					adjust();
				}, val -> colorButtonsAndpreviw.set(new Color(val, light.getGreen(), light.getBlue())));
				panels.add(sliderRed);
				controlPanel.add(sliderRed);
				
				SliderPanel sliderGreen = new SliderPanel(0, 255, () -> light.getGreen(), "", LABELS.getString("labelGreen"), val -> {
					try {
						light.setColor(light.getRed(), val, light.getBlue());
					} catch(Exception e) {}
					adjust();
				}, val -> colorButtonsAndpreviw.set(new Color(light.getRed(), val, light.getBlue())));
				panels.add(sliderGreen);
				controlPanel.add(sliderGreen);
				
				SliderPanel sliderBlu = new SliderPanel(0, 255, () -> light.getBlue(), "", LABELS.getString("labelBlue"), val -> {
					try {
						light.setColor(light.getRed(), light.getGreen(), val);
					} catch(Exception e) {}
					adjust();
				}, val -> colorButtonsAndpreviw.set(new Color(light.getRed(), light.getGreen(), val)));
				panels.add(sliderBlu);
				controlPanel.add(sliderBlu);
				
				panels.add(colorButtonsAndpreviw);
				controlPanel.add(colorButtonsAndpreviw);
			} else if("bg_rgb".equals(thisControl)) {
				JLabel l = new JLabel(LABELS.getString("labelBackgroundColor"));
				l.setBorder(BorderFactory.createEmptyBorder(2, 0, 5, 0));
				controlPanel.add(l, VerticalFlowLayout.HAlign.LEFT);
				
				ColorsPanel colorButtonsAndpreviw = new ColorsPanel(() -> new Color(light.getBGRed(), light.getBGGreen(), light.getBGBlue()), color -> {
					try {
						light.setBGColor(color.getRed(), color.getGreen(), color.getBlue());
					} catch (IOException e) {}
					adjust();
				});
				SliderPanel sliderRed = new SliderPanel(0, 255, () -> light.getBGRed(), "", LABELS.getString("labelRed"), val -> {
					try {
						light.setBGColor(val, light.getBGGreen(), light.getBGBlue());
					} catch(Exception e) {}
					adjust();
				}, val -> colorButtonsAndpreviw.set(new Color(val, light.getBGGreen(), light.getBGBlue())));
				panels.add(sliderRed);
				controlPanel.add(sliderRed);
				
				SliderPanel sliderGreen = new SliderPanel(0, 255, () -> light.getBGGreen(), "", LABELS.getString("labelGreen"), val -> {
					try {
						light.setBGColor(light.getBGRed(), val, light.getBGBlue());
					} catch(Exception e) {}
					adjust();
				}, val -> colorButtonsAndpreviw.set(new Color(light.getBGRed(), val, light.getBGBlue())));
				panels.add(sliderGreen);
				controlPanel.add(sliderGreen);
				
				SliderPanel sliderBlu = new SliderPanel(0, 255, () -> light.getBGBlue(), "", LABELS.getString("labelBlue"), val -> {
					try {
						light.setBGColor(light.getBGRed(), light.getBGGreen(), val);
					} catch(Exception e) {}
					adjust();
				}, val -> colorButtonsAndpreviw.set(new Color(light.getBGRed(), light.getBGGreen(), val)));
				panels.add(sliderBlu);
				controlPanel.add(sliderBlu);
				
				panels.add(colorButtonsAndpreviw);
				controlPanel.add(colorButtonsAndpreviw/*, VerticalFlowLayout2.HAlign.CENTER*/);
			}  else if("intensity".equals(thisControl)) {
				SliderPanel slider = new SliderPanel(0, 100, () -> light.getIntensity(), "%", LABELS.getString("labelIntensity"), val -> {
					try {
						light.setIntensity(val);
					} catch(Exception e) {}
					adjust();
				});
				panels.add(slider);
				controlPanel.add(slider);
			}  else if("reverse".equals(thisControl)) {
				BooleanPanel revPanel = new BooleanPanel(LABELS.getString("labelReverse"), () -> light.getReverse(), val -> {
					try {
						light.setReverse(val);
					} catch(Exception e) {}
					adjust();
				});
				panels.add(revPanel);
				controlPanel.add(revPanel, VerticalFlowLayout.HAlign.LEFT);
			}  else if("palette".equals(thisControl)) {
				ArrayList<PaletteDescription> palettes = new ArrayList<>();
				light.listAllPalettes().forEach(node -> palettes.add(new PaletteDescription(node.get("key").stringValue(), node.get("name").stringValue())) );
				PalettePanel pp = new PalettePanel(() -> light.getPalette(), val -> {
					try {
						light.setPalette(val);
					} catch(Exception e) {}
					adjust();
				}, palettes.toArray(PaletteDescription[]::new));
				panels.add(pp);
				controlPanel.add(pp, VerticalFlowLayout.HAlign.LEFT);
			}
		});

		invalidate();
		repaint();
		
		adjust();
	}
	
	private JsonNode getEffectDefinition(String key) {
		ArrayNode def = light.listEAllffectsDef();
		for(JsonNode d: def) {
			if(key.equals(d.path("key").stringValue(null))) {
				return d;
			}
		}
		return null;
	}
	
	@Override
	public void change(boolean on) throws IOException {
		light.change(on);
		adjust();
	}

	private void adjust() {
		switchAction.setSelected(light.isOn());
		if(((EffectDescription)effectsCombo.getSelectedItem()).key.equals(light.getEffect()) == false) {
			effectsCombo.setSelectedItem(new EffectDescription(light.getEffect()));
		}
		panels.forEach(AdjustableControl::adjust);
	}
	
	// user for Effects and Palettes
	record EffectDescription(String key, String description, boolean sound, boolean active) implements Comparable<EffectDescription> {
		public EffectDescription {}
		
		public EffectDescription(String key) {
			this(key, null, false, false);
		}
		
		@Override
		public String toString() {
			return description;
		}
		
		@Override
		public boolean equals(Object o) {
			return ((EffectDescription)o).key.equals(key);
		}

		@Override
		public int compareTo(EffectDescription kd) {
			if(kd.active != active) return active ? -1 : 1;
			return description.compareTo(kd.description);
		}
	}
	
	record PaletteDescription(String key, String description) {
		@Override
		public String toString() {
			return description;
		}
	}
	
	private static class ColorsPanel extends JPanel implements AdjustableControl {
		private static final long serialVersionUID = 1L;
		private final Supplier<Color> valSupplier;
		private final JPanel previewColorPanel = new JPanel();

		public ColorsPanel(Supplier<Color> val, Consumer<Color> setter) {
			super(new VerticalFlowLayout(VerticalFlowLayout.VAlign.TOP, VerticalFlowLayout.HAlign.CENTER, 0, 2));
			setBorder(BorderFactory.createEmptyBorder(2, 0, 3, 0));
			setOpaque(false);
			valSupplier = val;

			JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
			buttonsPanel.setOpaque(false);
			buttonsPanel.add(getRGBButton(Color.RED, setter));
			buttonsPanel.add(getRGBButton(Color.GREEN, setter));
			buttonsPanel.add(getRGBButton(Color.BLUE, setter));
			buttonsPanel.add(getRGBButton(Color.YELLOW, setter));
			buttonsPanel.add(getRGBButton(new Color(255, 0, 255) , setter)); // violet
			buttonsPanel.add(getRGBButton(Color.BLACK , setter));
			buttonsPanel.add(getRGBButton(Color.WHITE, setter));
			this.add(buttonsPanel);

			previewColorPanel.setBorder(BorderFactory.createLineBorder(Color.GRAY));
			previewColorPanel.setPreferredSize(new Dimension(190, 10));
			this.add(previewColorPanel);
		}
		
		public void set(Color color) {
			previewColorPanel.setBackground(color);
		}

		@Override
		public void adjust() {
			previewColorPanel.setBackground(valSupplier.get());
		}
		
		private static JButton getRGBButton(Color color, Consumer<Color> setter) {
			JButton b = new JButton(new AbstractAction() {
				@Override
				public void actionPerformed(ActionEvent e) {
					setter.accept(color);
				}
			});
			b.setBorder(BorderFactory.createEmptyBorder(10, 11, 8, 11));
			b.setBackground(color);
			return b;
		}
	}
	
	private static class BooleanPanel extends JCheckBox implements AdjustableControl {
		private static final long serialVersionUID = 1L;
		private final BooleanSupplier valSupplier;
		
		public BooleanPanel(String label, BooleanSupplier valSupplier, Consumer<Boolean> setter) {
			super(label);
			this.valSupplier = valSupplier;
			setHorizontalTextPosition(SwingConstants.LEFT);
			setBorder(BorderFactory.createEmptyBorder(3, 0, 3, 0));
			addActionListener(e -> {
				setter.accept(isSelected());
			});
			adjust();
		}
		
		@Override
		public void adjust() {
			setSelected(valSupplier.getAsBoolean());
		}
	}
	
	private static class PalettePanel extends JPanel implements AdjustableControl {
		private static final long serialVersionUID = 1L;
		private final JComboBox<PaletteDescription> palettesCombo;
		private final Supplier<String> valSupplier;
		
		public PalettePanel(Supplier<String> valSupplier, Consumer<String> setter, PaletteDescription[] palettes) {
			super(new FlowLayout(FlowLayout.LEFT, 0, 5));
			setOpaque(false);
			this.valSupplier = valSupplier;
			palettesCombo = new JComboBox<PaletteDescription>(palettes);
			palettesCombo.setSelectedItem(new PaletteDescription(valSupplier.get(), null));
			var preferred = palettesCombo.getPreferredSize();
			palettesCombo.setPreferredSize(new Dimension(preferred.width, preferred.height - 2));
			palettesCombo.addActionListener(e -> {
				setter.accept(((PaletteDescription)palettesCombo.getSelectedItem()).key);
			});
			add(new JLabel(LABELS.getString("labelPalette") + "  "));
			add(palettesCombo);
		}

		@Override
		public void adjust() {
			if(((PaletteDescription)palettesCombo.getSelectedItem()).key.equals(valSupplier.get()) == false) {
				palettesCombo.setSelectedItem(new PaletteDescription(valSupplier.get(), null));
			}
		}
	}
}

/*
    {
      "key": "fade",
      "name": "Fade",
      "description": "Smoothly fades brightness using a sine wave",
      "controls": [
        "rgb",
        "speed"
      ]
    },
*/