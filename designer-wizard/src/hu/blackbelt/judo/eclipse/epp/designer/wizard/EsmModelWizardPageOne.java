package hu.blackbelt.judo.eclipse.epp.designer.wizard;

import static hu.blackbelt.judo.eclipse.epp.designer.wizard.Activator.log;
import static org.eclipse.core.resources.ResourcesPlugin.getWorkspace;

import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

import org.eclipse.core.runtime.CoreException;
import org.eclipse.core.runtime.IConfigurationElement;
import org.eclipse.core.runtime.IPath;
import org.eclipse.core.runtime.Platform;
import org.eclipse.core.runtime.preferences.InstanceScope;
import org.eclipse.emf.common.notify.Notifier;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.eclipse.jface.viewers.ArrayContentProvider;
import org.eclipse.jface.viewers.ComboViewer;
import org.eclipse.jface.viewers.ISelectionChangedListener;
import org.eclipse.jface.viewers.IStructuredSelection;
import org.eclipse.jface.viewers.LabelProvider;
import org.eclipse.jface.viewers.SelectionChangedEvent;
import org.eclipse.jface.viewers.StructuredSelection;
import org.eclipse.jface.wizard.WizardPage;
import org.eclipse.sirius.business.api.modelingproject.ModelingProject;
import org.eclipse.sirius.business.api.session.Session;
import org.eclipse.sirius.business.api.session.SessionManager;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.KeyEvent;
import org.eclipse.swt.events.KeyListener;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Text;
import org.osgi.service.prefs.Preferences;

import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders;

public class EsmModelWizardPageOne extends WizardPage {
	public static final String WORKSPACE_ROOT_LOCATION_STRING = getWorkspace().getRoot().getLocation().toString();

	public static final String REGEX = "^[a-zA-Z](_?[0-9a-zA-Z])*$";
	public static final String REGEX_DESCRIPTION = 
			"Name's length must be at least 1 character and can contain: "
			+ "English letters (a-z, A-Z)" 
			+ ", digits (0-9) (but cannot start with digit)"
			+ ", underscore (_) (only one between any two character).";

	public static final String DEFAULT_PROJECT_NAME = "Judo_Default_Project";

	private Composite container;
	private Text projectNameText;
	private ComboViewer dropDownMenu;
		
	public static final IPath PLUGIN_DIRECTORY = Activator.getDefault().getStateLocation();

	private Model selectedModel;

	public EsmModelWizardPageOne() {
		super("Create new Judo project");
		setTitle("Create new Judo project");
		setDescription("Name the new Judo project and select a template or create a new one.");
	}
	
	@Override
	public void createControl(Composite parent) {
		container = new Composite(parent, SWT.NONE);

		GridLayout layout = new GridLayout(2, false);
		GridData gd = new GridData(GridData.FILL_HORIZONTAL);
		container.setLayout(layout);

		/*
		 *               |--------------------| 
		 * Project name: | projectName        | 
		 *               |--------------------|
		 */
		Label projectNameLabel = new Label(container, SWT.NONE);
		projectNameLabel.setText("Project name: ");

		projectNameText = new Text(container, SWT.BORDER | SWT.SINGLE);
		projectNameText.setText(generateDefaultName());
		projectNameText.selectAll();
		projectNameText.setFocus();
		projectNameText.setToolTipText(REGEX_DESCRIPTION);

		projectNameText.addKeyListener(new KeyListener() {
			@Override
			public void keyPressed(KeyEvent e) {
			}

			@Override
			public void keyReleased(KeyEvent e) {
				if (projectNameCheck(projectNameText.getText())) {
					projectNameText.setForeground(null);
				} else {
					projectNameText.setForeground(new Color(Display.getCurrent(), 255, 0, 0));
				}
			}
		});

		projectNameText.setLayoutData(gd);

		/*
		 *                   |---------------------------------------| 
		 * Project template: | /projectName/model/projectName.model  |
		 *                   |---------------------------------------|
		 */
		Label dropDownMenuLabel = new Label(container, SWT.NONE);
		
		//dropDownMenu = new Combo(container, SWT.DROP_DOWN);
		dropDownMenu = new ComboViewer(container, SWT.READ_ONLY);
		dropDownMenu.getCombo().setLayoutData(gd);
		dropDownMenu.setContentProvider(ArrayContentProvider.getInstance());
		dropDownMenu.setLabelProvider(new LabelProvider() {
		    @Override
		    public String getText(Object element) {
		        if (element instanceof Model) {
		        	try {
		        		return ((Model) element).getName();
		        	} catch (Exception e) {
		        		return "Could not determinate name";
		        	}
		        }
		        return super.getText(element);
		    }
		});
		
		dropDownMenuLabel.setText("Project template: ");
		
		List<Model> selectable = collectTemplates();
		dropDownMenu.setInput(selectable);
		
		
		dropDownMenu.addSelectionChangedListener(new ISelectionChangedListener() {
		    @Override
		    public void selectionChanged(SelectionChangedEvent event) {
		        IStructuredSelection selection = (IStructuredSelection) event
		            .getSelection();
		        selectedModel = (Model) selection.getFirstElement();
		        
				setPageComplete(true);		        
		    }
		});

		
		// Configuring the selected model template
		for (Model model : selectable) {
			if (Activator.getDefaultTemplateName().equals(model.getName())) {
				dropDownMenu.setSelection(new StructuredSelection(model));				
			}
		}
		
		setControl(container);
		
	}

	public String getProjectName() {
		return projectNameText.getText();
	}
	
	public Model getSelectedModel() {
		return selectedModel;
	}

	//////////////////////////
	//    HELPER METHODS    //
	//////////////////////////
	
	private List<Model> collectTemplates() {
		
		List<Model> selectable = new ArrayList<>();
		
		Model emptyModel = NamespaceBuilders.newModelBuilder().withName(Activator.NEW_TEMPLATE).build();
		
		selectable.add(emptyModel);
		
		// The following will read all existing extensions for the defined ID
		IConfigurationElement[] configELements = Platform.getExtensionRegistry()
				.getConfigurationElementsFor("hu.blackbelt.judo.eclipse.designer.newmodelwizard");
		
		
		for (IConfigurationElement configurationElement : configELements) {
			try {
				final Object modelProviderObj = configurationElement.createExecutableExtension("modelProvider");
				if (modelProviderObj instanceof EsmTemplateModelProvider) {
					EsmTemplateModelProvider emEsmTemplateModelProvider = (EsmTemplateModelProvider) modelProviderObj;
					selectable.add(emEsmTemplateModelProvider.getProvidedModel());
				}
			} catch (CoreException e) {
				log.error("Unable to collect extension point template", e);
			}
		}	
		
		// selectable.addAll(getAllOpenedEsmModel());
		
		return selectable;
	}
	

	private boolean projectNameCheck(final String name) {
		setPageComplete(false);
		if (name.isEmpty()) {
			setErrorMessage("Project name can't be empty");
			return false;
		}
		if (!name.matches(REGEX)) {
			setErrorMessage("Invalid project name");
			return false;
		}
		final File isDirectoryExists = new File(WORKSPACE_ROOT_LOCATION_STRING, name);
		if(isDirectoryExists.exists() && isDirectoryExists.isDirectory()) {
			setErrorMessage("Project " + name + " already exists.");
			return false;
		}
		setErrorMessage(null);
		setPageComplete(true);
		return true;
	}

	private String generateDefaultName() {
		int i = 0;
		String toReturn = DEFAULT_PROJECT_NAME;
		while (!projectNameCheck(toReturn)) {
			toReturn = DEFAULT_PROJECT_NAME + "_" + (++i);
		}
		return toReturn;
	}

	
	/*
	 * Iterate all modeling viewport to get all of the models.
	 */
	/*
	private Collection<Model> getAllOpenedEsmModel() {
		Set<Model> models = new  HashSet<Model>();
        for (Session session : Collections.unmodifiableCollection(SessionManager.INSTANCE.getSessions())) {
        	for (Resource resource : session.getAllSessionResources()) {
        		models.addAll((Collection<? extends Model>) getEsmModelStream(resource).collect(Collectors.toSet()));
        		Iterator<EObject> iter = resource.getAllContents();
        		while (iter.hasNext()) {
        			EObject obj = iter.next();
        		}
        	}        	
        }
        return models.stream().map(e -> EcoreUtil.copy(e)).collect(Collectors.toSet());
 	}
	
	@SuppressWarnings({"WeakerAccess", "NullableProblems", "unchecked"})
	public <T> Stream<T> getEsmModelStream(Resource resource) {
	    final Iterable<EObject> contents = resource::getAllContents;
	    return StreamSupport.stream(contents.spliterator(), false)
	            .filter(e -> Model.class.isAssignableFrom(e.getClass())).map(e -> (T) e);
	} */

}
