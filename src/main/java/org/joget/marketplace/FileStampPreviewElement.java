package org.joget.marketplace;

import java.util.LinkedHashMap;
import java.util.Map;

import org.joget.apps.app.model.AppDefinition;
import org.joget.apps.app.service.AppPluginUtil;
import org.joget.apps.app.service.AppUtil;
import org.joget.apps.form.model.Element;
import org.joget.apps.form.model.Form;
import org.joget.apps.form.model.FormBuilderPalette;
import org.joget.apps.form.model.FormBuilderPaletteElement;
import org.joget.apps.form.model.FormData;
import org.joget.apps.form.model.FormRow;
import org.joget.apps.form.model.FormRowSet;
import org.joget.apps.form.service.FormUtil;
import org.joget.workflow.util.WorkflowUtil;

/**
 * Form element that shows the file the user uploaded with the image/text stamp already on it,
 * and lets the user change the stamp before saving. The settings the user ends up with are kept
 * in this element's field, and File Add Image Tool applies them when the form is saved.
 */
public class FileStampPreviewElement extends Element implements FormBuilderPaletteElement {

    private static final String MESSAGE_PATH = "messages/FileAddImageTool";
    private static final String[] MESSAGE_KEYS = {
        "addImage", "addText", "text", "textFontSize", "textColor", "padding", "position",
        "topLeft", "topRight", "bottomLeft", "bottomRight",
        "element.refresh", "element.manualPosition", "element.uploadFirst", "element.previewing",
        "element.posX", "element.posY", "element.size", "element.saveNote", "element.show", "element.apply", "element.cancel", "element.zoomHint", "element.dragHint", "element.dragTextHint", "element.dragBothHint",
        "element.customImage", "element.useDefaultImage", "element.customImageInUse", "element.customImageDefault", "element.customImageInvalid",
        "element.dialogTitle", "element.imageSection", "element.textSection",
        "preview.error", "preview.nothingToAdd"
    };

    @Override
    public String getName() {
        return message("element.label");
    }

    @Override
    public String getVersion() {
        return "7.0.5";
    }

    @Override
    public String getDescription() {
        return message("element.desc");
    }

    @Override
    public String getLabel() {
        return message("element.label");
    }

    @Override
    public String getClassName() {
        return getClass().getName();
    }

    @Override
    public String getPropertyOptions() {
        return AppUtil.readPluginResource(getClassName(), "/properties/FileStampPreviewElement.json", null, true, MESSAGE_PATH);
    }

    @Override
    public String renderTemplate(FormData formData, Map dataModel) {
        Map<String, String> msg = new LinkedHashMap<>();
        for (String key : MESSAGE_KEYS) {
            msg.put(key.replace('.', '_'), message(key));
        }
        msg.put("builderHint", message("element.builderHint"));
        dataModel.put("msg", msg);
        dataModel.put("msgJson", toJson(msg));

        // defaults from the element settings, then what was saved before
        Map<String, String> settings = defaultSettings(this);
        Map<String, String> saved = StampSettings.parse(FormUtil.getElementPropertyValue(this, formData));
        // a saved image stays in the field, the page script reads it from there
        saved.remove("customImage");
        settings.putAll(saved);

        String ownId = getPropertyString(FormUtil.PROPERTY_ID);
        String paramName = FormUtil.getElementParameterName(this);
        String sourceField = getPropertyString("sourceFileFieldId");
        String sourceParam = paramName != null && ownId != null && paramName.endsWith(ownId)
                ? paramName.substring(0, paramName.length() - ownId.length()) + sourceField : sourceField;

        Form rootForm = FormUtil.findRootForm(this);
        AppDefinition appDef = AppUtil.getCurrentAppDefinition();
        String contextPath = WorkflowUtil.getHttpServletRequest() != null ? WorkflowUtil.getHttpServletRequest().getContextPath() : "";

        Map<String, String> config = new LinkedHashMap<>();
        config.put("formId", rootForm != null ? rootForm.getPropertyString(FormUtil.PROPERTY_ID) : "");
        config.put("elementId", ownId);
        config.put("sourceParam", sourceField == null ? "" : sourceParam);
        config.put("paramName", paramName);
        config.put("readonly", String.valueOf(FormUtil.isReadonly(this, formData)));
        config.put("allowCustomImage", String.valueOf(allowsCustomImage(this)));
        config.put("url", contextPath + "/web/json/app/" + appDef.getAppId() + "/" + appDef.getVersion()
                + "/plugin/" + FileAddImageTool.class.getName() + "/service");
        StringBuilder json = new StringBuilder(toJson(config));
        json.setLength(json.length() - 1);
        json.append(",\"settings\":").append(toJson(settings)).append("}");
        dataModel.put("configJson", json.toString());

        dataModel.put("value", FormUtil.getElementPropertyValue(this, formData));

        return FormUtil.generateElementHtml(this, formData, "FileStampPreviewElement.ftl", dataModel);
    }

    /**
     * The settings the element is configured with, with a fallback for what is not set.
     */
    static Map<String, String> defaultSettings(Element element) {
        Map<String, String> settings = new LinkedHashMap<>();
        settings.put("addImage", "true".equals(element.getPropertyString("addImage")) ? "true" : "false");
        settings.put("sourceImgPosition", "staticPosition");
        settings.put("positionDirectionImg", valueOr(element.getPropertyString("positionDirectionImg"), "bottomLeft"));
        settings.put("sourceImgPositionx", "300");
        settings.put("sourceImgPositiony", "300");
        settings.put("sourceImgPadding", valueOr(element.getPropertyString("sourceImgPadding"), "10"));
        settings.put("sourceImgScale", valueOr(element.getPropertyString("sourceImgScale"), "100"));
        settings.put("addText", "true".equals(element.getPropertyString("addText")) ? "true" : "false");
        settings.put("text", valueOr(element.getPropertyString("text"), ""));
        settings.put("textFontSize", valueOr(element.getPropertyString("textFontSize"), "12"));
        settings.put("textColor", valueOr(element.getPropertyString("textColor"), "#000000"));
        settings.put("textPosition", "staticPosition");
        settings.put("positionDirectionText", valueOr(element.getPropertyString("positionDirectionText"), "bottomRight"));
        settings.put("textPositionx", "100");
        settings.put("textPositiony", "480");
        settings.put("textPadding", valueOr(element.getPropertyString("textPadding"), "5"));
        // anything invalid in the configuration is dropped
        return StampSettings.sanitize(settings);
    }

    /**
     * Whether users may upload their own image, decided by the element setting and checked on the server.
     */
    static boolean allowsCustomImage(Element element) {
        return "true".equals(element.getPropertyString("allowCustomImage"));
    }

    private static String valueOr(String value, String fallback) {
        return value == null || value.trim().isEmpty() ? fallback : value.trim();
    }

    @Override
    public FormRowSet formatData(FormData formData) {
        String id = getPropertyString(FormUtil.PROPERTY_ID);
        if (id == null) {
            return null;
        }
        // only validated settings are stored
        Map<String, String> chosen = StampSettings.parse(FormUtil.getElementPropertyValue(this, formData));
        if (!allowsCustomImage(this)) {
            chosen.remove("customImage");
        }
        String value = StampSettings.serialize(chosen);
        if (value.isEmpty()) {
            return null;
        }
        FormRow row = new FormRow();
        row.setProperty(id, value);
        FormRowSet rowSet = new FormRowSet();
        rowSet.add(row);
        return rowSet;
    }

    private String message(String key) {
        return AppPluginUtil.getMessage("org.joget.marketplace.FileAddImageTool." + key, getClassName(), MESSAGE_PATH);
    }

    private static String toJson(Map<String, String> map) {
        StringBuilder sb = new StringBuilder("{");
        boolean first = true;
        for (Map.Entry<String, String> entry : map.entrySet()) {
            if (!first) {
                sb.append(',');
            }
            first = false;
            sb.append('"').append(escape(entry.getKey())).append("\":\"").append(escape(entry.getValue())).append('"');
        }
        return sb.append('}').toString();
    }

    private static String escape(String value) {
        if (value == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (char c : value.toCharArray()) {
            switch (c) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': break;
                case '\t': sb.append("\\t"); break;
                case '<': sb.append("\\u003c"); break;
                case '>': sb.append("\\u003e"); break;
                default: sb.append(c);
            }
        }
        return sb.toString();
    }

    // form builder palette

    @Override
    public String getFormBuilderCategory() {
        return FormBuilderPalette.CATEGORY_CUSTOM;
    }

    @Override
    public int getFormBuilderPosition() {
        return 210;
    }

    @Override
    public String getFormBuilderIcon() {
        return "<i class=\"fas fa-stamp\"></i>";
    }

    @Override
    public String getFormBuilderTemplate() {
        return "<label class='label'>" + message("element.label") + "</label><span>" + message("element.builderHint") + "</span>";
    }
}
