package hu.blackbelt.judo.eclipse.epp.designer.wizard;

import org.eclipse.core.runtime.preferences.InstanceScope;
import org.eclipse.e4.core.services.log.Logger;
import org.eclipse.ui.PlatformUI;
import org.eclipse.ui.plugin.AbstractUIPlugin;
import org.osgi.framework.BundleContext;

/**
 * The activator class controls the plug-in life cycle
 */
@SuppressWarnings("restriction")
public class Activator extends AbstractUIPlugin {

	// The plug-in ID
	public static final String BASE_PLUGIN_ID = "hu.blackbelt.judo.eclipse.epp.package.designer";
	public static final String PLUGIN_ID = "hu.blackbelt.judo.eclipse.epp.package.designer.wizard"; //$NON-NLS-1$
	public static final String NEW_TEMPLATE = "New Empty Esm Model";

	// The shared instance
	private static Activator plugin;
	
	public static Logger log;
	
	/**
	 * The constructor
	 */
	public Activator() {
		
	}
	
	public static Activator getPlugin() {
		return plugin;
	}

	@Override
	public void start(BundleContext context) throws Exception {
		super.start(context);
		plugin = this;
		log = PlatformUI.getWorkbench().getService(Logger.class);
	}

	@Override
	public void stop(BundleContext context) throws Exception {
		plugin = null;
		super.stop(context);
	}

	/**
	 * Returns the shared instance
	 *
	 * @return the shared instance
	 */
	public static Activator getDefault() {
		return plugin;
	}
	
	
	public static String getDefaultTemplateName() {
		// read values from the instance scope 
		return InstanceScope.INSTANCE.getNode(PLUGIN_ID).get("defaultModelTemplate", NEW_TEMPLATE);
	}
}
