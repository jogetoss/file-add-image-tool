package org.joget.marketplace;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;

import org.joget.apps.app.model.AppDefinition;

import org.joget.apps.app.service.AppPluginUtil;
import org.joget.apps.app.service.AppService;
import org.joget.apps.app.service.AppUtil;
import org.joget.apps.form.model.Element;
import org.joget.apps.form.model.Form;
import org.joget.apps.form.model.FormData;
import org.joget.apps.form.model.FormRow;
import org.joget.apps.form.model.FormRowSet;
import org.joget.apps.form.service.FileUtil;
import org.joget.apps.form.service.FormUtil;
import org.joget.commons.util.FileStore;
import org.joget.commons.util.LogUtil;
import org.joget.plugin.base.DefaultApplicationPlugin;
import org.joget.plugin.base.PluginWebSupport;
import org.joget.workflow.model.WorkflowAssignment;
import org.joget.workflow.util.WorkflowUtil;
import org.springframework.web.multipart.MultipartFile;

import com.lowagie.text.Image;
import com.lowagie.text.exceptions.BadPasswordException;
import com.lowagie.text.pdf.BaseFont;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfReader;
import com.lowagie.text.pdf.PdfStamper;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.ImageType;
import org.apache.pdfbox.rendering.PDFRenderer;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;

public class FileAddImageTool extends DefaultApplicationPlugin implements PluginWebSupport {

    private final static String MESSAGE_PATH = "messages/FileAddImageTool";

    @Override
    public String getName() {
        return AppPluginUtil.getMessage("org.joget.marketplace.FileAddImageTool.pluginLabel", getClassName(), MESSAGE_PATH);
    }

    @Override
    public String getVersion() {
        return "7.0.5";
    }

    @Override
    public String getClassName() {
        return getClass().getName();
    }

    @Override
    public String getLabel() {
        //support i18n
        return AppPluginUtil.getMessage("org.joget.marketplace.FileAddImageTool.pluginLabel", getClassName(), MESSAGE_PATH);
    }

    @Override
    public String getDescription() {
        //support i18n
        return AppPluginUtil.getMessage("org.joget.marketplace.FileAddImageTool.pluginDesc", getClassName(), MESSAGE_PATH);
    }

    @Override
    public String getPropertyOptions() {
        return AppUtil.readPluginResource(getClassName(), "/properties/FileAddImageTool.json", null, true, MESSAGE_PATH);
    }

    @Override
    public Object execute(Map map) {
        AppService appService = (AppService) AppUtil.getApplicationContext().getBean("appService");
        AppDefinition appDef = AppUtil.getCurrentAppDefinition();

        // source file
        String formDefIdSourceFile = (String) map.get("formDefIdSourceFile");
        String sourceFileFieldId = (String) map.get("sourceFileFieldId");
        String sourceFileRecordId = (String) map.get("sourceFileRecordId");

        // output file
        String formDefIdOutputFile = (String) map.get("formDefIdOutputFile");
        String outputFileFieldId = (String) map.get("outputFileFieldId");
        String outputFileRecordId = (String) map.get("outputFileRecordId");

        // data to add into pdf
        String addImage = (String) map.get("addImage");
        String sourceImgFormDefId = (String) map.get("sourceImgFormDefId");
        String sourceImgFieldId = (String) map.get("sourceImgFieldId");
        String sourceImgRecordId = (String) map.get("sourceImgRecordId");

        WorkflowAssignment wfAssignment = (WorkflowAssignment) map.get("workflowAssignment");
        if (wfAssignment != null) {
            if (sourceFileRecordId != null && sourceFileRecordId.equals("")) {
                sourceFileRecordId = appService.getOriginProcessId(wfAssignment.getProcessId());
            }
            if (sourceImgRecordId != null && sourceImgRecordId.equals("")) {
                sourceImgRecordId = appService.getOriginProcessId(wfAssignment.getProcessId());
            }
            if (outputFileRecordId != null && outputFileRecordId.equals("")) {
                outputFileRecordId = appService.getOriginProcessId(wfAssignment.getProcessId());
            }
        }

        if (formDefIdSourceFile != null && formDefIdOutputFile != null) {
            try {
                FormData formData = new FormData();

                // get pdf
                formData.setPrimaryKeyValue(sourceFileRecordId);
                Form loadForm = appService.viewDataForm(appDef.getId(), appDef.getVersion().toString(), formDefIdSourceFile, null, null, null, formData, null, null);
                Element el = FormUtil.findElement(sourceFileFieldId, loadForm, formData);
                File srcFile = FileUtil.getFile(FormUtil.getElementPropertyValue(el, formData), loadForm, sourceFileRecordId);

                byte[] customImageContent = null;
                // with a File Stamp Preview element, the image and the stamp settings come from the element,
                // with the changes the user made in it on top. The stamp settings of this tool are not used.
                String stampSettingsFieldId = (String) map.get("stampSettingsFieldId");
                if (stampSettingsFieldId != null && !stampSettingsFieldId.trim().isEmpty()) {
                    Element settingsElement = FormUtil.findElement(stampSettingsFieldId.trim(), loadForm, formData);
                    if (settingsElement != null && FileStampPreviewElement.class.getName().equals(settingsElement.getClassName())) {
                        map = new HashMap(map);
                        map.putAll(FileStampPreviewElement.defaultSettings(settingsElement));
                        map.putAll(StampSettings.parse(FormUtil.getElementPropertyValue(settingsElement, formData)));
                        addImage = (String) map.get("addImage");
                        // the image the user uploaded, only when the element allows it
                        if (FileStampPreviewElement.allowsCustomImage(settingsElement)) {
                            customImageContent = StampSettings.decodeImage((String) map.get("customImage"));
                        }
                        map.remove("customImage");

                        sourceImgFormDefId = settingsElement.getPropertyString("sourceImgFormDefId");
                        sourceImgFieldId = settingsElement.getPropertyString("sourceImgFieldId");
                        sourceImgRecordId = settingsElement.getPropertyString("sourceImgRecordId");
                        if ((sourceImgRecordId == null || sourceImgRecordId.isEmpty()) && wfAssignment != null) {
                            sourceImgRecordId = appService.getOriginProcessId(wfAssignment.getProcessId());
                        }
                    } else {
                        LogUtil.warn(getClassName(), "File Stamp Preview element \"" + stampSettingsFieldId + "\" not found in form " + formDefIdSourceFile);
                    }
                }

                String filePaths = srcFile.getPath();
                FormRowSet frs = new FormRowSet();

                List<String> fileList = getFilesList(filePaths);
                StringBuilder resultBuilder = new StringBuilder();
              
                for (String filePath : fileList) {
                    File uploadedFile = new File(filePath.trim());
                    String fileExt = FilenameUtils.getExtension(uploadedFile.getName());
                    boolean isPdf = fileExt.equalsIgnoreCase("pdf");
                    boolean isImage = fileExt.equalsIgnoreCase("png") || fileExt.equalsIgnoreCase("jpg") || fileExt.equalsIgnoreCase("jpeg");
                    if (!isPdf && !isImage) {
                        // unsupported file type
                        continue;
                    }

                    try {
                        byte[] srcFileContent;
                        try (FileInputStream fileIS = new FileInputStream(uploadedFile)) {
                            srcFileContent = fileIS.readAllBytes();
                        }

                        // get image to be added
                        byte[] srcImgFileContent = null;
                        if (customImageContent != null && "true".equals(addImage)) {
                            srcImgFileContent = customImageContent;
                        } else if (addImage != null && addImage.equals("true") && sourceImgRecordId != null && !sourceImgRecordId.isEmpty()) {
                            File imageToAdd = getFileFromForm(appService, appDef, sourceImgFormDefId, sourceImgFieldId, sourceImgRecordId);
                            if (imageToAdd != null) {
                                srcImgFileContent = FileUtils.readFileToByteArray(imageToAdd);
                            }
                        }

                        StampResult result = stampFile(srcFileContent, fileExt, srcImgFileContent, map);

                        // write to file (the original content if no image and text were added)
                        String fileName = writeFile(uploadedFile, appService, appDef, formDefIdOutputFile, outputFileRecordId, result.content, isPdf ? "pdf" : fileExt, result.dataType);

                        if (resultBuilder.length() > 0) {
                            resultBuilder.append(";");
                        }
                        resultBuilder.append(fileName);
                    } catch (Exception ex) {
                        // a file that cannot be stamped (damaged or protected) must not stop the others
                        LogUtil.error(getClassName(), ex, "Unable to stamp " + uploadedFile.getName());
                    }
                }

                if (!fileList.isEmpty()) {
                    FormRow row = new FormRow();
                    row.put(outputFileFieldId, resultBuilder.toString());
                    frs.add(row);
                    appService.storeFormData(appDef.getAppId(), appDef.getVersion().toString(), formDefIdOutputFile, frs, outputFileRecordId);
                }

            } catch (Exception ex) {
                LogUtil.error(getClassName(), ex, ex.getMessage());
            }
        }
        return null;
    }

    /** The content of a stamped file and what was added to it. */
    protected static class StampResult {
        byte[] content;
        // "", "image", "text" or "imageText"
        String dataType = "";
    }

    /**
     * Stamps the image and/or text (as set in the plugin properties) onto one file.
     * Used for both the actual run and the preview so they always give the same result.
     *
     * @param srcContent content of the PDF/PNG/JPG file to stamp
     * @param fileExt extension of the source file
     * @param stampImgContent content of the image to add, null if there is none
     * @param map plugin properties
     */
    protected StampResult stampFile(byte[] srcContent, String fileExt, byte[] stampImgContent, Map map) throws Exception {
        boolean addImage = "true".equals(map.get("addImage"));
        String text = (String) map.get("text");
        // nothing to write without any text
        boolean addText = "true".equals(map.get("addText")) && text != null && !text.trim().isEmpty();
        String textFontSize = (String) map.get("textFontSize");
        String textColor = (String) map.get("textColor");
        String sourceImgPosition = (String) map.get("sourceImgPosition");
        String textPosition = (String) map.get("textPosition");
        String positionDirectionImg = (String) map.get("positionDirectionImg");
        String positionDirectionText = (String) map.get("positionDirectionText");
        String sourceImgPositionx = (String) map.get("sourceImgPositionx");
        String sourceImgPositiony = (String) map.get("sourceImgPositiony");
        String textPositionx = (String) map.get("textPositionx");
        String textPositiony = (String) map.get("textPositiony");
        String sourceImgPadding = (String) map.get("sourceImgPadding");
        String textPadding = (String) map.get("textPadding");

        BufferedImage stampImage = null;
        if (addImage) {
            if (stampImgContent != null) {
                stampImage = ImageIO.read(new ByteArrayInputStream(stampImgContent));
            }
            if (stampImage == null) {
                LogUtil.warn(getClassName(), "Add image is enabled but no image was found. Please check the image record ID.");
            }

            // resize the image (percent of its original size) before it is placed
            int scale = parseScale((String) map.get("sourceImgScale"));
            if (stampImage != null && scale != 100) {
                stampImage = scaleImage(stampImage, scale);
                ByteArrayOutputStream scaled = new ByteArrayOutputStream();
                ImageIO.write(stampImage, "png", scaled);
                stampImgContent = scaled.toByteArray();
            }
        }

        StampResult result = new StampResult();

        if (fileExt.equalsIgnoreCase("pdf")) {
            // each step stamps the output of the previous one, so the result is always a single PDF
            byte[] pdfContent = srcContent;

            if (stampImage != null) {
                pdfContent = addImageToPDF(pdfContent, stampImgContent, stampImage, "pdf", sourceImgPosition, positionDirectionImg, sourceImgPositionx, sourceImgPositiony, sourceImgPadding);
                result.dataType = "image";
            }

            if (addText) {
                pdfContent = addTextToPDF(pdfContent, text, textFontSize, textColor, "pdf", textPosition, positionDirectionText, textPositionx, textPositiony, textPadding);
                result.dataType = result.dataType.equals("image") ? "imageText" : "text";
            }

            result.content = pdfContent;
            return result;
        }

        // png, jpg, jpeg: keep the original file when there is nothing to add
        if (stampImage == null && !addText) {
            result.content = srcContent;
            return result;
        }
        BufferedImage image = SourceImage.read(srcContent, fileExt);
        if (stampImage != null) {
            image = addImageToImage(image, stampImage, fileExt, sourceImgPosition, positionDirectionImg, sourceImgPositionx, sourceImgPositiony, sourceImgPadding);
            result.dataType = "image";
        }
        if (addText) {
            image = addTextToImage(image, text, textFontSize, textColor, fileExt, textPosition, positionDirectionText, textPositionx, textPositiony, textPadding);
            result.dataType = result.dataType.equals("image") ? "imageText" : "text";
        }

        ByteArrayOutputStream os = new ByteArrayOutputStream();
        ImageIO.write(image, fileExt, os);
        result.content = os.toByteArray();
        return result;
    }

    /**
     * Gets the file uploaded in a field of a form record.
     */
    protected File getFileFromForm(AppService appService, AppDefinition appDef, String formDefId, String fieldId, String recordId) throws IOException {
        FormData formData = new FormData();
        formData.setPrimaryKeyValue(recordId);
        Form form = appService.viewDataForm(appDef.getId(), appDef.getVersion().toString(), formDefId, null, null, null, formData, null, null);
        Element element = FormUtil.findElement(fieldId, form, formData);
        return FileUtil.getFile(FormUtil.getElementPropertyValue(element, formData), form, recordId);
    }

    @Override
    public void webService(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (!"previewUpload".equals(request.getParameter("action"))) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        // used by the File Stamp Preview element, for any logged in user
        if (WorkflowUtil.isCurrentUserAnonymous()) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(buildUploadPreview(request));
    }

    private static final long MAX_UPLOAD_PREVIEW_SIZE = 20L * 1024 * 1024;

    /**
     * Preview for the File Stamp Preview element: stamps the file the user just uploaded
     * (not saved yet) using the element's settings and the changes the user made.
     * The element's settings and the image are read from the form definition,
     * only the values in {@link StampSettings} are taken from the browser.
     */
    private String buildUploadPreview(HttpServletRequest request) {
        List<String> notes = new ArrayList<>();
        try {
            MultipartFile upload = FileStore.getFile("file");
            if (upload == null || upload.isEmpty()) {
                return previewError(message("element.noFile"));
            }
            if (upload.getSize() > MAX_UPLOAD_PREVIEW_SIZE) {
                return previewError(message("element.fileTooLarge"));
            }
            String fileExt = FilenameUtils.getExtension(upload.getOriginalFilename() == null ? "" : upload.getOriginalFilename()).toLowerCase();
            if (!(fileExt.equals("pdf") || fileExt.equals("png") || fileExt.equals("jpg") || fileExt.equals("jpeg"))) {
                return previewError(message("preview.noteUnsupportedSource"));
            }

            AppService appService = (AppService) AppUtil.getApplicationContext().getBean("appService");
            AppDefinition appDef = AppUtil.getCurrentAppDefinition();

            // the element in the form definition, not anything sent by the browser
            FormData formData = new FormData();
            Form form = appService.viewDataForm(appDef.getId(), appDef.getVersion().toString(), request.getParameter("formId"), null, null, null, formData, null, null);
            Element element = form == null ? null : FormUtil.findElement(request.getParameter("elementId"), form, formData);
            if (element == null || !FileStampPreviewElement.class.getName().equals(element.getClassName())) {
                return previewError(message("element.notFound"));
            }

            // defaults from the element, then what the user changed
            Map<String, String> settings = new HashMap<>(FileStampPreviewElement.defaultSettings(element));
            settings.putAll(StampSettings.parse(request.getParameter("settings")));
            // the image the user uploaded, only when the element allows it
            boolean customRequested = settings.containsKey("customImage") && FileStampPreviewElement.allowsCustomImage(element);
            byte[] customImage = customRequested ? StampSettings.decodeImage(settings.get("customImage")) : null;
            settings.remove("customImage");
            Map map = new HashMap(settings);
            map.put("addImage", settings.getOrDefault("addImage", "false"));
            map.put("addText", settings.getOrDefault("addText", "false"));
            if (!"true".equals(map.get("addImage")) && !"true".equals(map.get("addText"))) {
                return previewError(message("preview.nothingToAdd"));
            }

            byte[] stampImgContent = null;
            if ("true".equals(map.get("addImage"))) {
                File imageFile = customImage != null ? null : findFile(appService, appDef, element.getPropertyString("sourceImgFormDefId"), element.getPropertyString("sourceImgFieldId"), element.getPropertyString("sourceImgRecordId"));
                if (customImage != null) {
                    stampImgContent = customImage;
                } else if (imageFile != null) {
                    stampImgContent = FileUtils.readFileToByteArray(imageFile);
                } else {
                    stampImgContent = placeholderImage();
                    notes.add(message("preview.notePlaceholderImage"));
                }
                if (customRequested && customImage == null) {
                    notes.add(message("preview.noteCustomImageInvalid"));
                }
            }

            return renderPreviewResponse(upload.getBytes(), fileExt, stampImgContent, map, notes);
        } catch (BadPasswordException ex) {
            return previewError(message("preview.protectedPdf"));
        } catch (Exception ex) {
            LogUtil.error(getClassName(), ex, "Unable to generate preview of uploaded file");
            return previewError(message("preview.error"));
        }
    }

    private String message(String key) {
        return AppPluginUtil.getMessage("org.joget.marketplace.FileAddImageTool." + key, getClassName(), MESSAGE_PATH);
    }

    /**
     * Stamps the file with the given settings and returns the first page as a PNG data URL in a json response.
     */
    private String renderPreviewResponse(byte[] srcContent, String fileExt, byte[] stampImgContent, Map map, List<String> notes) throws Exception {
        StampResult result = stampFile(srcContent, fileExt, stampImgContent, map);

        BufferedImage preview;
        if (fileExt.equalsIgnoreCase("pdf")) {
            try (PDDocument document = PDDocument.load(result.content)) {
                preview = new PDFRenderer(document).renderImageWithDPI(0, 130f, ImageType.RGB);
                if (document.getNumberOfPages() > 1) {
                    notes.add(message("preview.noteFirstPage"));
                }
            }
        } else {
            preview = ImageIO.read(new ByteArrayInputStream(result.content));
        }
        preview = scaleDown(preview, 1400);

        ByteArrayOutputStream os = new ByteArrayOutputStream();
        ImageIO.write(preview, "png", os);

        StringBuilder json = new StringBuilder("{\"success\":true,\"notes\":[");
        for (int i = 0; i < notes.size(); i++) {
            json.append(i > 0 ? "," : "").append('"').append(escapeJson(notes.get(i))).append('"');
        }
        json.append("],\"image\":\"data:image/png;base64,").append(Base64.getEncoder().encodeToString(os.toByteArray())).append("\"");
        String drag = dragGeometry(srcContent, fileExt, stampImgContent, map);
        if (drag != null) {
            json.append(",\"drag\":").append(drag);
        }
        return json.append("}").toString();
    }

    /**
     * Where the image and the text sit on the page and how big they are, so the popup can let the user drag them.
     * Uses the same position calculation and fonts as the stamping itself. Returns null when there is nothing to move.
     * Every item has its box (bx, by, w, h) and the offset (mx, my) from the box to the X and Y the user sets.
     */
    private String dragGeometry(byte[] srcContent, String fileExt, byte[] stampImgContent, Map map) {
        try {
            boolean withImage = stampImgContent != null && "true".equals(map.get("addImage"));
            String text = (String) map.get("text");
            boolean withText = "true".equals(map.get("addText")) && text != null && !text.trim().isEmpty();
            if (!withImage && !withText) {
                return null;
            }
            boolean isPdf = fileExt.equalsIgnoreCase("pdf");
            String ext = isPdf ? "pdf" : fileExt;
            int pageW;
            int pageH;
            if (isPdf) {
                PdfReader reader = new PdfReader(srcContent);
                try {
                    com.lowagie.text.Rectangle area = visibleArea(reader, 1);
                    pageW = (int) area.getWidth();
                    pageH = (int) area.getHeight();
                } finally {
                    reader.close();
                }
            } else {
                BufferedImage source = SourceImage.read(srcContent, fileExt);
                pageW = source.getWidth();
                pageH = source.getHeight();
            }

            StringBuilder items = new StringBuilder();

            if (withImage) {
                BufferedImage stamp = ImageIO.read(new ByteArrayInputStream(stampImgContent));
                int scale = parseScale((String) map.get("sourceImgScale"));
                int width = Math.max(1, (int) Math.round(stamp.getWidth() * scale / 100.0));
                int height = Math.max(1, (int) Math.round(stamp.getHeight() * scale / 100.0));
                String[] xy = adjustPosition(pageW, pageH, width, height, ext,
                        (String) map.get("sourceImgPosition"), (String) map.get("positionDirectionImg"),
                        (String) map.get("sourceImgPositionx"), (String) map.get("sourceImgPositiony"), (String) map.get("sourceImgPadding")).split(",");
                items.append("\"logo\":{\"bx\":").append(Integer.parseInt(xy[0].trim())).append(",\"by\":").append(Integer.parseInt(xy[1].trim()))
                        .append(",\"w\":").append(width).append(",\"h\":").append(height).append(",\"mx\":0,\"my\":0}");
            }

            if (withText) {
                int fontSize = parseFontSize((String) map.get("textFontSize"));
                Font font = new Font("Arial", Font.BOLD, fontSize);
                String[] measured = getStringWidth(text, font).split(",");
                String[] xy = adjustPosition(pageW, pageH, Integer.parseInt(measured[0].trim()), Integer.parseInt(measured[1].trim()), ext,
                        (String) map.get("textPosition"), (String) map.get("positionDirectionText"),
                        (String) map.get("textPositionx"), (String) map.get("textPositiony"), (String) map.get("textPadding")).split(",");
                int tx = Integer.parseInt(xy[0].trim());
                int ty = Integer.parseInt(xy[1].trim());

                // the box the text really covers, with the same font the stamping draws it with
                double width;
                double height;
                double top;
                double offsetY;
                if (isPdf) {
                    BaseFont baseFont = BaseFont.createFont(BaseFont.HELVETICA, BaseFont.WINANSI, BaseFont.EMBEDDED);
                    width = baseFont.getWidthPoint(text, fontSize);
                    double ascent = baseFont.getFontDescriptor(BaseFont.ASCENT, fontSize);
                    double descent = baseFont.getFontDescriptor(BaseFont.DESCENT, fontSize);
                    height = ascent - descent;
                    // measured from the bottom of the page, the text sits on its baseline at ty
                    top = ty + descent;
                    offsetY = -descent;
                } else {
                    BufferedImage scratch = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
                    Graphics2D g2d = scratch.createGraphics();
                    g2d.setFont(font);
                    FontMetrics metrics = g2d.getFontMetrics();
                    width = metrics.stringWidth(text);
                    int ascent = metrics.getAscent();
                    height = ascent + metrics.getDescent();
                    g2d.dispose();
                    // the image text is drawn 10 below the calculated y
                    top = ty + 10 - ascent;
                    offsetY = ascent - 10;
                }
                if (items.length() > 0) {
                    items.append(",");
                }
                items.append("\"text\":{\"bx\":").append(tx).append(",\"by\":").append(String.format(java.util.Locale.ROOT, "%.2f", top))
                        .append(",\"w\":").append(String.format(java.util.Locale.ROOT, "%.2f", width))
                        .append(",\"h\":").append(String.format(java.util.Locale.ROOT, "%.2f", height))
                        .append(",\"mx\":0,\"my\":").append(String.format(java.util.Locale.ROOT, "%.2f", offsetY)).append("}");
            }

            return "{\"pageW\":" + pageW + ",\"pageH\":" + pageH + ",\"origin\":\"" + (isPdf ? "bottomLeft" : "topLeft") + "\"," + items + "}";
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * The first file of a form record field, null if the record is not set or has no file.
     */
    private File findFile(AppService appService, AppDefinition appDef, String formDefId, String fieldId, String recordId) {
        if (isBlank(formDefId) || isBlank(fieldId) || isBlank(recordId)) {
            return null;
        }
        try {
            File file = getFileFromForm(appService, appDef, formDefId, fieldId, recordId);
            if (file != null) {
                File first = new File(getFilesList(file.getPath()).get(0).trim());
                if (first.isFile()) {
                    return first;
                }
            }
        } catch (Exception e) {
            LogUtil.debug(getClassName(), "Preview unable to load file from " + formDefId + "." + fieldId + " (" + recordId + "): " + e.getMessage());
        }
        return null;
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private String previewError(String message) {
        return "{\"success\":false,\"message\":\"" + escapeJson(message) + "\"}";
    }

    private String escapeJson(String value) {
        StringBuilder sb = new StringBuilder();
        for (char c : value.toCharArray()) {
            switch (c) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': break;
                case '\t': sb.append("\\t"); break;
                default: sb.append(c);
            }
        }
        return sb.toString();
    }

    private byte[] placeholderImage() throws IOException {
        BufferedImage image = new BufferedImage(160, 80, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = image.createGraphics();
        g2d.setColor(new Color(0xE0E0E0));
        g2d.fillRect(0, 0, 160, 80);
        g2d.setColor(Color.GRAY);
        g2d.drawRect(0, 0, 159, 79);
        g2d.setFont(new Font("Arial", Font.BOLD, 18));
        g2d.drawString("IMAGE", 50, 46);
        g2d.dispose();
        ByteArrayOutputStream os = new ByteArrayOutputStream();
        ImageIO.write(image, "png", os);
        return os.toByteArray();
    }

    private BufferedImage scaleDown(BufferedImage image, int maxWidth) {
        if (image.getWidth() <= maxWidth) {
            return image;
        }
        int height = (int) Math.round(image.getHeight() * ((double) maxWidth / image.getWidth()));
        BufferedImage scaled = new BufferedImage(maxWidth, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = scaled.createGraphics();
        g2d.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION, java.awt.RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2d.drawImage(image, 0, 0, maxWidth, height, null);
        g2d.dispose();
        return scaled;
    }

    private String writeFile(File uploadedFile, AppService appService, AppDefinition appDef, String formDefIdOutputFile, String outputFileRecordId, byte[] outputPDFFileContent, String extension, String dataType) throws IOException {
        // the name tells what was added, the original content keeps the name
        String suffix = "";
        if (dataType.equals("image")) {
            suffix = "_withImage";
        } else if (dataType.equals("text")) {
            suffix = "_withText";
        } else if (dataType.equals("imageText")) {
            suffix = "_withImageAndText";
        }
        String fileName = FilenameUtils.removeExtension(uploadedFile.getName()) + suffix + "." + extension;

        String tableName = appService.getFormTableName(appDef, formDefIdOutputFile);
        String path = FileUtil.getUploadPath(tableName, outputFileRecordId);
        final File file = new File(path + fileName);
        FileUtils.writeByteArrayToFile(file, outputPDFFileContent);
        return fileName;
    }

    public List<String> getFilesList(String filePaths) {
        String[] fileArray = filePaths.split(";");
        List<String> fileList = new ArrayList<>();

        String directoryPath = "";
        for (String filePath : fileArray) {
            String fullPath = "";
            String trimmedPath = filePath.trim();
            int lastSeparatorIndex = trimmedPath.lastIndexOf(File.separator);
            if (lastSeparatorIndex != -1) {
                directoryPath = trimmedPath.substring(0, lastSeparatorIndex);
                String fileName = trimmedPath.substring(lastSeparatorIndex + 1);
                fullPath = directoryPath + File.separator + fileName;
            } else {
                fullPath = directoryPath + File.separator + trimmedPath;
            }
            fileList.add(fullPath);
        }
        return fileList;
    }

    public BufferedImage addImageToImage(BufferedImage sourceImage, BufferedImage stampImage, String fileExt, String position, String positionDirection, String srcX, String srcY, String padding) {
        BufferedImage combinedImage = new BufferedImage(
                sourceImage.getWidth(),
                sourceImage.getHeight(),
                sourceImage.getType());
        Graphics2D g2d = combinedImage.createGraphics();

        // get x,y
        String finalPositionImg = adjustPosition(sourceImage.getWidth(), sourceImage.getHeight(), stampImage.getWidth(), stampImage.getHeight(), fileExt, position, positionDirection, srcX, srcY, padding);
        String[] partsImg = finalPositionImg.split(",");
        int x = Integer.parseInt(partsImg[0].trim());
        int y = Integer.parseInt(partsImg[1].trim());

        g2d.drawImage(sourceImage, 0, 0, null);
        g2d.drawImage(stampImage, x, y, null);
        g2d.dispose();
        return combinedImage;
    }

    public BufferedImage addTextToImage(BufferedImage sourceImage, String text, String fontSizeStr, String textColor, String fileExt, String position, String positionDirection, String srcX, String srcY, String padding) {
        Graphics2D g2d = sourceImage.createGraphics();

        int fontSize = parseFontSize(fontSizeStr);
        Font font = new Font("Arial", Font.BOLD, fontSize);
        
        // get width and height of text
        String widthHeightText = getStringWidth(text, font);
        String[] partsWidthHeightText= widthHeightText.split(",");
        int widthText = Integer.parseInt(partsWidthHeightText[0].trim());
        int heightText = Integer.parseInt(partsWidthHeightText[1].trim());
          
        // get x,y
        String finalPositionImg = adjustPosition(sourceImage.getWidth(), sourceImage.getHeight(), widthText, heightText, fileExt, position, positionDirection, srcX, srcY, padding);
        String[] partsImg = finalPositionImg.split(",");
        int x = Integer.parseInt(partsImg[0].trim());
        int y = Integer.parseInt(partsImg[1].trim()) + 10;

        Color color = parseColor(textColor);
        g2d.setColor(color);
        g2d.setFont(font);

        g2d.drawString(text, x, y);
        g2d.dispose();

        return sourceImage;
    }

    public byte[] addImageToPDF(byte[] srcPDF, byte[] srcImg, BufferedImage stampImage,  String fileExt, String position, String positionDirection, String srcX, String srcY, String padding) throws Exception {
        ByteArrayOutputStream os = new ByteArrayOutputStream();
    
        PdfReader reader = new PdfReader(srcPDF);
        PdfStamper stamper = new PdfStamper(reader, os);
    
        int totalPages = reader.getNumberOfPages();

        for (int i = 1; i <= totalPages; i++) {
            // get x,y, pages can have different sizes
            com.lowagie.text.Rectangle area = visibleArea(reader, i);
            String[] partsImg = adjustPosition((int) area.getWidth(), (int) area.getHeight(), stampImage.getWidth(), stampImage.getHeight(), fileExt, position, positionDirection, srcX, srcY, padding).split(",");
            float x = area.getLeft() + Integer.parseInt(partsImg[0].trim());
            float y = area.getBottom() + Integer.parseInt(partsImg[1].trim());

            Image img = Image.getInstance(srcImg);
            img.setAbsolutePosition(x, y);
            stamper.getOverContent(i).addImage(img);
        }
        stamper.close();
        return os.toByteArray();
    }

    public byte[] addTextToPDF(byte[] srcPDF, String text, String fontSizeStr, String textColor, String fileExt, String position, String positionDirection, String srcX, String srcY, String padding) throws Exception {
        ByteArrayOutputStream os = new ByteArrayOutputStream();
    
        PdfReader reader = new PdfReader(srcPDF);
        PdfStamper stamper = new PdfStamper(reader, os);
    
        int totalPages = reader.getNumberOfPages();
    
        int fontSize = parseFontSize(fontSizeStr);
        Font font = new Font("Arial", Font.BOLD, fontSize);
        Color color = parseColor(textColor);
        // get width and height of text
        String widthHeightText = getStringWidth(text, font);
        String[] partsWidthHeightText= widthHeightText.split(",");
        int widthText = Integer.parseInt(partsWidthHeightText[0].trim());
        int heightText = Integer.parseInt(partsWidthHeightText[1].trim());

        for (int i = 1; i <= totalPages; i++) {
            // get x,y, pages can have different sizes
            com.lowagie.text.Rectangle area = visibleArea(reader, i);
            String[] partsImg = adjustPosition((int) area.getWidth(), (int) area.getHeight(), widthText, heightText, fileExt, position, positionDirection, srcX, srcY, padding).split(",");
            float x = area.getLeft() + Integer.parseInt(partsImg[0].trim());
            float y = area.getBottom() + Integer.parseInt(partsImg[1].trim());

            PdfContentByte over = stamper.getOverContent(i);
               
            over.beginText();
            over.setFontAndSize(BaseFont.createFont(BaseFont.HELVETICA, BaseFont.WINANSI, BaseFont.EMBEDDED), fontSize);
            over.setColorFill(color);
            over.setTextMatrix(x, y);
            over.showText(text);
            over.endText();
        }
        stamper.close();
        return os.toByteArray();
    }

    /**
     * The part of a page that is actually seen (the crop box, turned the way the page is shown),
     * in the coordinates the stamp is drawn with.
     */
    private com.lowagie.text.Rectangle visibleArea(PdfReader reader, int page) {
        com.lowagie.text.Rectangle media = reader.getPageSize(page);
        com.lowagie.text.Rectangle crop = reader.getCropBox(page);
        float left = Math.max(media.getLeft(), crop.getLeft());
        float bottom = Math.max(media.getBottom(), crop.getBottom());
        float right = Math.min(media.getRight(), crop.getRight());
        float top = Math.min(media.getTop(), crop.getTop());

        switch (reader.getPageRotation(page)) {
            case 90:
                return new com.lowagie.text.Rectangle(bottom, media.getRight() - right, top, media.getRight() - left);
            case 180:
                return new com.lowagie.text.Rectangle(media.getRight() - right, media.getTop() - top, media.getRight() - left, media.getTop() - bottom);
            case 270:
                return new com.lowagie.text.Rectangle(media.getTop() - top, left, media.getTop() - bottom, right);
            default:
                return new com.lowagie.text.Rectangle(left, bottom, right, top);
        }
    }

    /**
     * Text color is optional in apps configured before the color option existed,
     * so fall back to black when it is missing or not a valid color.
     */
    protected Color parseColor(String textColor) {
        if (textColor != null && !textColor.trim().isEmpty()) {
            try {
                return Color.decode(textColor.trim());
            } catch (NumberFormatException e) {
                LogUtil.warn(getClassName(), "Invalid text color \"" + textColor + "\", using black.");
            }
        }
        return Color.BLACK;
    }

    protected int parseFontSize(String fontSizeStr) {
        if (fontSizeStr != null && !fontSizeStr.trim().isEmpty()) {
            try {
                return Integer.parseInt(fontSizeStr.trim());
            } catch (NumberFormatException e) {
                LogUtil.warn(getClassName(), "Invalid font size \"" + fontSizeStr + "\", using 12.");
            }
        }
        return 12;
    }

    /**
     * Image size in percent, 100 (original size) if it is not set or not valid.
     */
    protected int parseScale(String scale) {
        if (scale != null && !scale.trim().isEmpty()) {
            try {
                int value = Integer.parseInt(scale.trim());
                if (value >= 5 && value <= 400) {
                    return value;
                }
            } catch (NumberFormatException e) {
                // use the original size
            }
        }
        return 100;
    }

    /**
     * Resizes the image, keeping transparency. Large reductions are done in steps for a smoother result.
     */
    protected BufferedImage scaleImage(BufferedImage source, int percent) {
        int targetWidth = Math.max(1, (int) Math.round(source.getWidth() * percent / 100.0));
        int targetHeight = Math.max(1, (int) Math.round(source.getHeight() * percent / 100.0));
        // keep the result at a sensible size
        if (targetWidth > 4000 || targetHeight > 4000) {
            double limit = 4000.0 / Math.max(targetWidth, targetHeight);
            targetWidth = Math.max(1, (int) Math.round(targetWidth * limit));
            targetHeight = Math.max(1, (int) Math.round(targetHeight * limit));
        }

        BufferedImage current = source;
        if (current.getType() != BufferedImage.TYPE_INT_ARGB) {
            BufferedImage argb = new BufferedImage(current.getWidth(), current.getHeight(), BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = argb.createGraphics();
            g.drawImage(current, 0, 0, null);
            g.dispose();
            current = argb;
        }
        while (current.getWidth() > targetWidth * 2 || current.getHeight() > targetHeight * 2) {
            current = resizeOnce(current, Math.max(targetWidth, current.getWidth() / 2), Math.max(targetHeight, current.getHeight() / 2));
        }
        return resizeOnce(current, targetWidth, targetHeight);
    }

    private BufferedImage resizeOnce(BufferedImage image, int width, int height) {
        BufferedImage resized = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = resized.createGraphics();
        g.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION, java.awt.RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(java.awt.RenderingHints.KEY_RENDERING, java.awt.RenderingHints.VALUE_RENDER_QUALITY);
        g.drawImage(image, 0, 0, width, height, null);
        g.dispose();
        return resized;
    }

    public String adjustPosition(int width, int height, int dataWidth, int dataHeight, String fileExt, String position, String positionDirection, String x, String y, String padding){
        int paddingInt = 0;
        if(padding != null && !padding.equals("")){
            paddingInt = Integer.parseInt(padding);
        }
        // adjust positions
        if (position != null && !position.equals("")) {
            // if static position
            if (position.equals("staticPosition") && positionDirection != null) {
              
                switch (positionDirection) {
                    case "topLeft":
                        if(fileExt.equals("pdf"))
                            return (0 + paddingInt) + "," + (height - dataHeight - paddingInt);
                        else 
                            return (0 + paddingInt) + "," + (0 + paddingInt);
                    case "topRight":
                        if(fileExt.equals("pdf"))
                            return (width - dataWidth - paddingInt) + "," + (height - dataHeight - paddingInt);
                        else 
                            return (width - dataWidth - paddingInt) + "," + (0 + paddingInt);
                    case "bottomLeft":
                        if(fileExt.equals("pdf"))
                            return (0 + paddingInt) + "," + (0 + paddingInt);
                        else 
                            return (0 + paddingInt) + "," + (height - dataHeight - paddingInt);
                    case "bottomRight":
                        if(fileExt.equals("pdf"))
                            return (width - dataWidth - paddingInt) + "," + (0 + paddingInt);
                        else 
                            return (width - dataWidth - paddingInt) + "," + (height - dataHeight - paddingInt);
                    default:
                        return (0 + paddingInt) + "," + (0 + paddingInt);
                }
            
            } else {
                // if manual position
                return x + "," + y;
            }
        }
        return (0 + paddingInt) + "," + (0 + paddingInt);
    }

    public static String getStringWidth(String text, Font font) {
        // Create a temporary image to get the Graphics2D context
        BufferedImage image = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = image.createGraphics();

        // Set the font to the Graphics2D context
        g2d.setFont(font);

        // Get the FontMetrics for the specified font
        FontMetrics fontMetrics = g2d.getFontMetrics();

        // Get the width of the string
        int width = fontMetrics.stringWidth(text);
        int height = fontMetrics.getHeight();

        // Dispose of the Graphics2D context to free resources
        g2d.dispose();

        return width + "," + height;
    }
}
