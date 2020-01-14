package hu.blackbelt.judo.eclipse.epp.designer.wizard;

import static hu.blackbelt.judo.eclipse.epp.designer.wizard.EsmModelWizardPageOne.NEW_TEMPLATE;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.buildEsmModel;
import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.loadEsmModel;
import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.LoadArguments.esmLoadArgumentsBuilder;
import static java.util.UUID.randomUUID;
import static org.eclipse.core.resources.ResourcesPlugin.getWorkspace;
import static org.eclipse.emf.common.util.URI.createURI;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;

import org.eclipse.core.resources.IFile;
import org.eclipse.core.resources.IFolder;
import org.eclipse.core.resources.IProject;
import org.eclipse.core.resources.IResource;
import org.eclipse.core.resources.ResourceAttributes;
import org.eclipse.core.runtime.CoreException;
import org.eclipse.core.runtime.NullProgressMonitor;
import org.eclipse.emf.common.util.URI;
import org.eclipse.sirius.business.api.session.Session;
import org.eclipse.sirius.business.api.session.SessionManager;
import org.eclipse.sirius.ui.business.api.session.UserSession;

import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel.EsmValidationException;

public abstract class JudoProjectCreator {

	private static IProject project;
	private static IFolder modelFolder;
	private static IFile modelFile;
	private static IFile airdFile;

	/*
	 * workspace/
	 * |---project/
	 *     |---model/
	 *         |---diagram.aird
	 *         |---model.model
	 * |---project1/
	 *     |---model1/
	 *         |---diagram1.aird
	 *         |---model1.model
	 * ...
	 */
	
	public static void createProject(final String projectName, final String template, final ArrayList<IFile> modelTemplates) 
			throws Exception {
		createProject(projectName, template.equals(NEW_TEMPLATE), template, modelTemplates);
	}
	
	private static void createProject(final String projectName, final Boolean createNew, final String template, final ArrayList<IFile> modelTemplates)
			throws Exception {

		try {
			/*
			 * Create project
			 */
			project = getWorkspace().getRoot().getProject(projectName);
			project.create(new NullProgressMonitor());
			project.open(null);

			/*
			 * Create folder: /model
			 */
			modelFolder = project.getFolder("model");
			modelFolder.create(true, true, null);
			
			/*
			 * Create file: projectName.model
			 */
			modelFile = modelFolder.getFile(projectName + ".model");
			File tempModel = new File(projectName + randomUUID().toString() + ".model");
			EsmModel esmModel;
			
			if (createNew) {
				// create model
				esmModel = buildEsmModel()
						.uri(createURI(tempModel.toURI().toString()))
						.name(projectName)
						.build();
				esmModel.addContent(newModelBuilder().withName(projectName).build());
			} else {
				// load model
				IFile selectedModelFile = null, current;
				Iterator<IFile> it = modelTemplates.iterator();
				Boolean l = false;
				while(!l && it.hasNext()) {
					current = it.next();
					if (current.getFullPath().toString().equals(template)) {
						l = true;
						selectedModelFile = current;
					}
				}
				if(!l) {
					throw new FileNotFoundException();
				}
				esmModel = loadEsmModel(esmLoadArgumentsBuilder()
						.uri(createURI(tempModel.toURI().toString()))
						.file(selectedModelFile.getLocation().toFile())
						.name(projectName)
						.build());
			}
			
			esmModel.saveEsmModel();
			modelFile.create(new FileInputStream(tempModel), true, null);
			tempModel.delete();

			/*
			 * Create file: projectName.aird
			 */
			airdFile = modelFolder.getFile(projectName + ".aird");
			/*File temp = new File(projectName + randomUUID() + ".aird");
			FileWriter out = new FileWriter(temp);
			
			out.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
			out.append("<viewpoint:DAnalysis xmi:version=\"2.0\" xmlns:xmi=\"http://www.omg.org/XMI\" "
					+ "xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" "
					+ "xmlns:description=\"http://www.eclipse.org/sirius/description/1.1.0\" "
					+ "xmlns:viewpoint=\"http://www.eclipse.org/sirius/1.1.0\" "
					+ "xsi:schemaLocation=\"http://www.eclipse.org/sirius/description/1.1.0 "
					+ "http://www.eclipse.org/sirius/1.1.0#//description\" "
					+ "uid=\"" + randomUUID() + "\" "
					+ "selectedViews=\"" + randomUUID() + "\" version=\"14.1.0.201810161215\">\n");
			out.append("<semanticResources>" + projectName + ".model</semanticResources>\n");
			out.append("<ownedViews xmi:type=\"viewpoint:DView\" uid=\"" + randomUUID() + "\">\n");
			out.append("<viewpoint xmi:type=\"description:Viewpoint\" "
					+ "href=\"platform:/plugin/hu.blackbelt.judo.meta.esm.designer/description/esm.odesign#//@ownedViewpoints[name='viewpointModelling']\"/>\n");
			out.append("</ownedViews>\n");
			out.append("</viewpoint:DAnalysis>\n");
			
			out.close();
			
			airdFile.create(new FileInputStream(temp), true, null);
			temp.delete();*/
			
			airdFile.create(null, true, null);
			URI sessionResourceURI = URI.createPlatformResourceURI(airdFile.getFullPath().toString(), true);
			
			//Exception thrown here TODO: debug
			Session createdSession = SessionManager.INSTANCE.getSession(sessionResourceURI, null);
			createdSession.open(null);
			
			UserSession userSession = UserSession.from(createdSession);
			userSession.selectViewpoint("Design");
			
			/*
			 * Sirius session doc
			 * https://www.eclipse.org/sirius/doc/2.0.x/developer/Architecture.html
			 */
			
		} catch (Exception e) {
			project.delete(true, null);
			project = null;
			if (e instanceof CoreException) {
				throw new Exception("Unable to create new project: " + e.getMessage());
			}
			if (e instanceof FileNotFoundException) {
				throw new Exception("Unable to find selected model");
			}
			if (e instanceof IOException) {
				throw new Exception("Unable to create file to save model: " + e.getMessage());
			}
			if (e instanceof EsmValidationException) {
				throw new Exception("Unable to validate model: " + e.getMessage());
			}
			throw new Exception("Unknown exception: " + e.getMessage());
		}
	}
	
}
