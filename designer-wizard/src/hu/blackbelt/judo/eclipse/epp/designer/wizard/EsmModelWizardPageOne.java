package hu.blackbelt.judo.eclipse.epp.designer.wizard;

import static hu.blackbelt.judo.eclipse.epp.designer.wizard.Activator.log;
import static org.eclipse.core.resources.ResourcesPlugin.getWorkspace;

import java.io.File;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.eclipse.core.runtime.CoreException;
import org.eclipse.core.runtime.IConfigurationElement;
import org.eclipse.core.runtime.Platform;
import org.eclipse.jface.viewers.ArrayContentProvider;
import org.eclipse.jface.viewers.ComboViewer;
import org.eclipse.jface.viewers.ISelectionChangedListener;
import org.eclipse.jface.viewers.IStructuredSelection;
import org.eclipse.jface.viewers.LabelProvider;
import org.eclipse.jface.viewers.SelectionChangedEvent;
import org.eclipse.jface.viewers.StructuredSelection;
import org.eclipse.jface.wizard.WizardPage;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.KeyEvent;
import org.eclipse.swt.events.KeyListener;
import org.eclipse.swt.events.MouseEvent;
import org.eclipse.swt.events.MouseListener;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Text;

import hu.blackbelt.judo.meta.esm.namespace.Model;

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
	private Boolean demoAccessPoint;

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
		projectNameText.setLayoutData(gd);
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


		/*
		 *                   |---------------------------------------| 
		 * Project template: | /projectName/model/projectName.model  |
		 *                   |---------------------------------------|
		 */
		Label dropDownMenuLabel = new Label(container, SWT.NONE);
		dropDownMenuLabel.setText("Project template: ");
		
		dropDownMenu = new ComboViewer(container, SWT.READ_ONLY);
		dropDownMenu.getCombo().setLayoutData(gd);
		dropDownMenu.setContentProvider(ArrayContentProvider.getInstance());
		dropDownMenu.setLabelProvider(new LabelProvider() {
		    @Override
		    public String getText(Object element) {
		        if (element instanceof ModelProviderStructure) {
		        	try {
		        		return ((ModelProviderStructure) element).getModel().getName();
		        	} catch (Exception e) {
		        		return "Could not determinate name";
		        	}
		        }
		        return super.getText(element);
		    }
		});
		
		
		List<ModelProviderStructure> selectable = collectTemplates();
		selectable.sort(new Comparator<ModelProviderStructure>() {
			@Override
			public int compare(ModelProviderStructure o1, ModelProviderStructure o2) {
				if(o1.getRank() < o2.getRank())
					return -1;
				if(o1.getRank() > o2.getRank())
					return 1;
				return 0;
			}
		});
		dropDownMenu.setInput(selectable);
		
		dropDownMenu.addSelectionChangedListener(new ISelectionChangedListener() {
		    @Override
		    public void selectionChanged(SelectionChangedEvent event) {
		        IStructuredSelection selection = (IStructuredSelection) event.getSelection();
		        selectedModel = ((ModelProviderStructure) selection.getFirstElement()).getModel();
		        
				setPageComplete(true);		        
		    }
		});

		
		// Configuring the selected model template
		for (ModelProviderStructure mps : selectable) {
			if(Activator.getDefaultTemplateName().equals(mps.getModel().getName())) {
				dropDownMenu.setSelection(new StructuredSelection(mps));		
				break;
			}
		}

		
		/*
		 * 					--
		 * demoAccessPoint |  |
		 * 					--
		 */
		//kinda lame solution -> need some improvement
		Label checkBoxLabel = new Label(container, SWT.NONE);
		checkBoxLabel.setText("demoAccessPoint");
		
		Button checkbox = new Button(container, SWT.CHECK);
		checkbox.setText("");
		demoAccessPoint = false;
		checkbox.addMouseListener(new MouseListener() {
			@Override
			public void mouseUp(MouseEvent e) {
				demoAccessPoint = !demoAccessPoint;
			}
			
			@Override
			public void mouseDown(MouseEvent e) { }
			@Override
			public void mouseDoubleClick(MouseEvent e) { }
		});
		
		setControl(container);
		
	}
	
	public String getProjectName() {
		return projectNameText.getText();
	}
	
	public Model getSelectedModel() {
		return selectedModel;
	}
	
	public Boolean getDemoAccessPoint() {
		return demoAccessPoint;
	}

	//////////////////////////
	//    HELPER METHODS    //
	//////////////////////////
	
	@SuppressWarnings("restriction")
	private List<ModelProviderStructure> collectTemplates() {
		
		List<ModelProviderStructure> selectable = new ArrayList<>();
		selectable.clear();
		
		// The following will read all existing extensions for the defined ID
		IConfigurationElement[] configELements = Platform.getExtensionRegistry()
				.getConfigurationElementsFor("hu.blackbelt.judo.eclipse.designer.newmodelwizard");
		
		
		for (IConfigurationElement configurationElement : configELements) {
			try {
				//final String modelProviderObj = configurationElement.getAttribute("rank");

				final Object modelProviderObj = configurationElement.createExecutableExtension("modelProvider");
				if (modelProviderObj instanceof EsmTemplateModelProvider) {
					EsmTemplateModelProvider emEsmTemplateModelProvider = (EsmTemplateModelProvider) modelProviderObj;
					final String rank = configurationElement.getAttribute("rank");
					selectable.add(new ModelProviderStructure(emEsmTemplateModelProvider.getProvidedModel(), rank));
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

}
