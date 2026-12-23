<#if includeMetaData>
    <div class="form-cell" ${elementMetaData!}>
        <label class="label">${element.properties.label!?html}</label>
        <span>${msg.builderHint!?html}</span>
    </div>
<#else>
    <div class="form-cell fsp" ${elementMetaData!} id="${elementParamName!}_fsp" style="display:none" data-config="${configJson!?html}" data-msg="${msgJson!?html}">
        <label class="label">${element.properties.label!?html}</label>
        <span class="fsp-trigger">
            <button type="button" class="form-button fsp-open">${msg.element_show!?html}</button>
            <span class="fsp-file"></span>
        </span>
        <div class="fsp-dialog" style="display:none">
            <div class="fsp-body">
                <div class="fsp-controls">
                    <div class="fsp-section">
                        <div class="fsp-section-title">${msg.element_imageSection!?html}</div>
                        <div class="fsp-cell">
                            <label class="fsp-check"><input type="checkbox" data-k="addImage" /> ${msg.addImage!?html}</label>
                        </div>
                        <div class="fsp-opts" data-opts="image">
                            <div class="fsp-cell">
                                <label class="fsp-label">${msg.position!?html}</label>
                                <select data-k="posImg">
                                    <option value="topLeft">${msg.topLeft!?html}</option>
                                    <option value="topRight">${msg.topRight!?html}</option>
                                    <option value="bottomLeft">${msg.bottomLeft!?html}</option>
                                    <option value="bottomRight">${msg.bottomRight!?html}</option>
                                    <option value="manual">${msg.element_manualPosition!?html}</option>
                                </select>
                            </div>
                            <div class="fsp-cell fsp-manual" data-manual="image">
                                <label class="fsp-label">${msg.element_posX!?html}</label>
                                <input type="number" data-k="sourceImgPositionx" />
                                <label class="fsp-label">${msg.element_posY!?html}</label>
                                <input type="number" data-k="sourceImgPositiony" />
                            </div>
                            <div class="fsp-cell">
                                <label class="fsp-label">${msg.padding!?html}</label>
                                <input type="number" min="0" max="9999" data-k="sourceImgPadding" />
                            </div>
                            <div class="fsp-cell">
                                <label class="fsp-label">${msg.element_size!?html}</label>
                                <div class="fsp-size">
                                    <input type="range" min="5" max="300" step="5" data-k="scaleRange" />
                                    <input type="number" min="5" max="400" data-k="sourceImgScale" />
                                </div>
                            </div>
                            <div class="fsp-cell fsp-custom-image" style="display:none">
                                <label class="fsp-label">${msg.element_customImage!?html}</label>
                                <input type="file" accept="image/png,image/jpeg" data-file="customImage" />
                                <div class="fsp-custom-state">
                                    <span class="fsp-custom-name"></span>
                                    <a href="#" class="fsp-custom-clear" style="display:none">${msg.element_useDefaultImage!?html}</a>
                                </div>
                            </div>
                        </div>
                    </div>
                    <div class="fsp-section">
                        <div class="fsp-section-title">${msg.element_textSection!?html}</div>
                        <div class="fsp-cell">
                            <label class="fsp-check"><input type="checkbox" data-k="addText" /> ${msg.addText!?html}</label>
                        </div>
                        <div class="fsp-opts" data-opts="text">
                            <div class="fsp-cell">
                                <label class="fsp-label">${msg.text!?html}</label>
                                <input type="text" maxlength="200" data-k="text" />
                            </div>
                            <div class="fsp-cell">
                                <label class="fsp-label">${msg.textFontSize!?html}</label>
                                <input type="number" min="1" max="200" data-k="textFontSize" />
                            </div>
                            <div class="fsp-cell">
                                <label class="fsp-label">${msg.textColor!?html}</label>
                                <input type="color" data-k="textColor" />
                            </div>
                            <div class="fsp-cell">
                                <label class="fsp-label">${msg.position!?html}</label>
                                <select data-k="posText">
                                    <option value="topLeft">${msg.topLeft!?html}</option>
                                    <option value="topRight">${msg.topRight!?html}</option>
                                    <option value="bottomLeft">${msg.bottomLeft!?html}</option>
                                    <option value="bottomRight">${msg.bottomRight!?html}</option>
                                    <option value="manual">${msg.element_manualPosition!?html}</option>
                                </select>
                            </div>
                            <div class="fsp-cell fsp-manual" data-manual="text">
                                <label class="fsp-label">${msg.element_posX!?html}</label>
                                <input type="number" data-k="textPositionx" />
                                <label class="fsp-label">${msg.element_posY!?html}</label>
                                <input type="number" data-k="textPositiony" />
                            </div>
                            <div class="fsp-cell">
                                <label class="fsp-label">${msg.padding!?html}</label>
                                <input type="number" min="0" max="9999" data-k="textPadding" />
                            </div>
                        </div>
                    </div>
                    <div class="fsp-note">${msg.element_saveNote!?html}</div>
                </div>
                <div class="fsp-preview">
                    <div class="fsp-msg"></div>
                    <div class="fsp-stage">
                        <div class="fsp-empty"></div>
                        <div class="fsp-img"></div>
                        <div class="fsp-spinner"></div>
                    </div>
                </div>
            </div>
        </div>
        <input type="hidden" id="${elementParamName!}" name="${elementParamName!}" value="${value!?html}" />
    </div>
    <style>
        .fsp-trigger { display: inline-flex; align-items: center; gap: 12px; flex-wrap: wrap; }
        .fsp-file { color: inherit; opacity: .65; font-size: 12px; word-break: break-all; }
        .fsp-dialog .fsp-body { display: grid; grid-template-columns: minmax(230px, 300px) minmax(0, 1fr); grid-template-rows: minmax(0, 1fr); gap: 24px; height: 100%; padding: 20px 24px; box-sizing: border-box; font-family: inherit; }
        .fsp-controls { min-height: 0; overflow: auto; padding-right: 8px; }
        .fsp-preview { display: flex; flex-direction: column; min-height: 0; min-width: 0; }
        .fsp-section { margin-bottom: 14px; }
        .fsp-section-title { font-weight: 600; padding: 6px 0; margin-bottom: 8px; border-bottom: 1px solid #e8e8e8; }
        .fsp-cell { margin-bottom: 8px; }
        .fsp-label { display: block; font-weight: 500; margin-bottom: 3px; }
        .fsp-check { display: inline-flex; align-items: center; gap: 6px; font-weight: 500; cursor: pointer; margin: 0; }
        .fsp-check input { margin: 0; }
        .fsp-dialog select, .fsp-dialog input[type=text], .fsp-dialog input[type=number] { width: 100%; max-width: 100%; height: 32px; padding: 4px 8px; border: 1px solid #d9d9d9; border-radius: 4px; background: #fff; font: inherit; }
        .fsp-dialog input[type=color] { width: 56px; height: 32px; padding: 2px; border: 1px solid #d9d9d9; border-radius: 4px; background: #fff; }
        .fsp-size { display: grid; grid-template-columns: 1fr 80px; gap: 10px; align-items: center; }
        .fsp-size input[type=range] { width: 100%; margin: 0; }
        .fsp-handle { position: absolute; z-index: 2; box-sizing: border-box; border: 2px dashed var(--jgt-link-color, #1677ff); background: rgba(22, 119, 255, .12); cursor: move; touch-action: none; }
        .fsp-handle.fsp-handle-text { z-index: 3; border-color: #fa8c16; background: rgba(250, 140, 22, .12); }
        .fsp-handle.fsp-handle-text:hover { background: rgba(250, 140, 22, .24); }
        .fsp-handle:hover { background: rgba(22, 119, 255, .22); }
        .fsp-handle.fsp-handle-text.fsp-dragging { background: rgba(250, 140, 22, .34); }
        .fsp-handle.fsp-dragging { background: rgba(22, 119, 255, .3); }
        .fsp-custom-state { font-size: 12px; margin-top: 4px; opacity: .8; }
        .fsp-custom-clear { margin-left: 8px; }
        .fsp-dialog input[type=file] { width: 100%; max-width: 100%; font: inherit; }
        .fsp-manual { display: none; grid-template-columns: auto 1fr auto 1fr; gap: 6px; align-items: center; }
        .fsp-manual .fsp-label { margin: 0; }
        .fsp-opts.fsp-off { display: none; }
        .fsp-note { font-size: 12px; opacity: .65; }
        .fsp-msg { font-size: 12px; opacity: .75; min-height: 16px; margin-bottom: 6px; }
        .fsp-msg.fsp-error { color: #cf1322; opacity: 1; }
        .fsp-stage { position: relative; flex: 1; min-height: 200px; border: 1px solid #e8e8e8; border-radius: 4px; background: #f5f5f5; }
        .fsp-img { position: absolute; top: 10px; right: 10px; bottom: 10px; left: 10px; overflow: auto; display: flex; justify-content: center; align-items: flex-start; }
        .fsp-img img { display: block; flex: none; max-width: 100%; max-height: 100%; width: auto; height: auto; object-fit: contain; background: #fff; box-shadow: 0 1px 4px rgba(0,0,0,.25); cursor: zoom-in; }
        .fsp-stage.fsp-zoom .fsp-img img { max-width: none; max-height: none; width: 100%; cursor: zoom-out; }
        .fsp-empty { position: absolute; top: 0; right: 0; bottom: 0; left: 0; display: flex; align-items: center; justify-content: center; opacity: .6; text-align: center; padding: 20px; }
        .fsp-stage.fsp-has-img .fsp-empty { display: none; }
        .fsp-stage.fsp-loading .fsp-img { opacity: .45; }
        .fsp-spinner { display: none; position: absolute; top: 50%; left: 50%; width: 28px; height: 28px; margin: -14px 0 0 -14px; border: 3px solid #d9d9d9; border-top-color: var(--jgt-link-color, #1677ff); border-radius: 50%; animation: fsp-spin .8s linear infinite; }
        .fsp-stage.fsp-loading .fsp-spinner { display: block; }
        @keyframes fsp-spin { to { transform: rotate(360deg); } }
        .fsp-ui-dialog { max-width: 96vw; }
        .fsp-ui-dialog .fsp-dialog { height: min(calc(100vh - 190px), 920px) !important; min-height: 380px; overflow: hidden; }
        .fsp-ui-dialog .ui-dialog-buttonpane { padding: 12px 24px; }
        .fsp-ui-dialog .ui-dialog-buttonpane button { cursor: pointer; padding: 8px 15px; border-radius: 6px; font-family: inherit; font-size: 14px; font-weight: 400; line-height: 1.2; background: var(--jgt-btn-colorPrimary, rgba(22, 119, 255, .9)); border: 1px solid var(--jgt-btn-colorPrimary, rgba(22, 119, 255, .9)); color: #fff; }
        .fsp-ui-dialog .ui-dialog-buttonpane button:hover { opacity: .88; }
        .fsp-ui-dialog .ui-dialog-buttonpane button.fsp-secondary { background: #fff; color: inherit; border: 1px solid #d9d9d9; }
        @media (max-width: 760px) {
            .fsp-ui-dialog .fsp-dialog { height: auto !important; max-height: calc(100vh - 200px) !important; overflow: auto !important; }
            .fsp-dialog .fsp-body { display: block; height: auto; }
            .fsp-controls { overflow: visible; padding-right: 0; }
            .fsp-preview { margin-top: 14px; }
            .fsp-stage { flex: none; height: 70vh; }
        }
    </style>
    <script>
        (function () {
            var root = document.getElementById("${elementParamName!}_fsp");
            if (!root || root.getAttribute("data-fsp-init")) {
                return;
            }
            root.setAttribute("data-fsp-init", "1");
            var $ = window.jQuery;

            var cfg = JSON.parse(root.getAttribute("data-config"));
            var msg = JSON.parse(root.getAttribute("data-msg"));
            var hidden = root.querySelector("input[type=hidden]");
            var dlg = root.querySelector(".fsp-dialog");
            var openBtn = root.querySelector(".fsp-open");
            var fileLabel = root.querySelector(".fsp-file");
            var stage = dlg.querySelector(".fsp-stage");
            var msgEl = dlg.querySelector(".fsp-msg");
            var imgEl = dlg.querySelector(".fsp-img");
            var emptyEl = dlg.querySelector(".fsp-empty");
            var readonly = cfg.readonly === "true";
            var timer = null;
            var requestId = 0;
            var opened = false;
            var snapshot = "";
            var applying = false;
            var customImage = "";
            var dragInfo = null;
            var placeHandles = [];
            var allowCustom = cfg.allowCustomImage === "true";
            var MAX_SIDE = 800, MAX_CHARS = 1000000;
            var useDialog = !!($ && $.fn && $.fn.dialog);
            var textFields = ["sourceImgPadding", "sourceImgScale", "sourceImgPositionx", "sourceImgPositiony", "text", "textFontSize", "textColor",
                "textPadding", "textPositionx", "textPositiony"];

            function field(k) {
                return dlg.querySelector("[data-k='" + k + "']");
            }

            function setCustomImage(dataUrl, name) {
                customImage = dataUrl || "";
                var label = dlg.querySelector(".fsp-custom-name");
                label.textContent = customImage ? (msg.element_customImageInUse + (name ? ": " + name : "")) : msg.element_customImageDefault;
                dlg.querySelector(".fsp-custom-clear").style.display = customImage ? "" : "none";
                if (!customImage) { dlg.querySelector("[data-file='customImage']").value = ""; }
            }

            // make the picture small in the browser first, so little data is sent and saved
            function shrinkImage(file, done, fail) {
                var reader = new FileReader();
                reader.onerror = fail;
                reader.onload = function () {
                    var img = new Image();
                    img.onerror = fail;
                    img.onload = function () {
                        var scale = Math.min(1, MAX_SIDE / Math.max(img.width, img.height));
                        for (var tries = 0; tries < 8; tries++) {
                            var canvas = document.createElement("canvas");
                            canvas.width = Math.max(1, Math.round(img.width * scale));
                            canvas.height = Math.max(1, Math.round(img.height * scale));
                            canvas.getContext("2d").drawImage(img, 0, 0, canvas.width, canvas.height);
                            var out = canvas.toDataURL("image/png");
                            if (out.length <= MAX_CHARS) { done(out); return; }
                            scale *= 0.75;
                        }
                        fail();
                    };
                    img.src = reader.result;
                };
                reader.readAsDataURL(file);
            }

            function applyToControls(s) {
                setCustomImage(allowCustom ? s.customImage : "", "");
                ["addImage", "addText"].forEach(function (k) { field(k).checked = s[k] === "true"; });
                textFields.forEach(function (k) {
                    if (s[k] !== undefined) { field(k).value = s[k]; }
                });
                field("scaleRange").value = Math.min(300, Math.max(5, parseInt(field("sourceImgScale").value, 10) || 100));
                field("posImg").value = s.sourceImgPosition === "manualPosition" ? "manual" : (s.positionDirectionImg || "bottomLeft");
                field("posText").value = s.textPosition === "manualPosition" ? "manual" : (s.positionDirectionText || "bottomRight");
            }

            function readControls() {
                var s = {};
                s.addImage = field("addImage").checked ? "true" : "false";
                s.addText = field("addText").checked ? "true" : "false";
                textFields.forEach(function (k) { s[k] = field(k).value; });
                var pi = field("posImg").value, pt = field("posText").value;
                s.sourceImgPosition = pi === "manual" ? "manualPosition" : "staticPosition";
                s.positionDirectionImg = pi === "manual" ? "bottomLeft" : pi;
                s.textPosition = pt === "manual" ? "manualPosition" : "staticPosition";
                s.positionDirectionText = pt === "manual" ? "bottomRight" : pt;
                if (allowCustom && customImage) { s.customImage = customImage; }
                return s;
            }

            function parse(str) {
                var s = {};
                (str || "").split("&").forEach(function (pair) {
                    var i = pair.indexOf("=");
                    if (i > 0) {
                        try { s[decodeURIComponent(pair.substring(0, i))] = decodeURIComponent(pair.substring(i + 1).replace(/\+/g, " ")); } catch (e) { }
                    }
                });
                return s;
            }

            function serialize(s) {
                return Object.keys(s).map(function (k) {
                    return encodeURIComponent(k) + "=" + encodeURIComponent(s[k]);
                }).join("&");
            }

            function updateGroups() {
                dlg.querySelector("[data-opts=image]").classList.toggle("fsp-off", !field("addImage").checked);
                dlg.querySelector("[data-opts=text]").classList.toggle("fsp-off", !field("addText").checked);
                dlg.querySelector("[data-manual=image]").style.display = field("posImg").value === "manual" ? "grid" : "none";
                dlg.querySelector("[data-manual=text]").style.display = field("posText").value === "manual" ? "grid" : "none";
            }

            function setEmpty(text) {
                placeHandles = [];
                dragInfo = null;
                imgEl.innerHTML = "";
                stage.classList.remove("fsp-has-img");
                emptyEl.textContent = text || "";
            }

            function showMessage(text, isError) {
                msgEl.textContent = text || "";
                msgEl.className = "fsp-msg" + (isError ? " fsp-error" : "");
            }

            function csrfHeaders() {
                var h = {};
                if (typeof ConnectionManager !== "undefined" && ConnectionManager.tokenName) {
                    h[ConnectionManager.tokenName] = ConnectionManager.tokenValue;
                }
                return h;
            }

            function sourceCell() {
                if (!cfg.sourceParam) { return null; }
                var inp = document.querySelector("input[name='" + cfg.sourceParam + "']");
                return inp ? inp.closest(".form-cell") : null;
            }

            function sourceDropzone() {
                var cell = sourceCell();
                var dzEl = cell ? cell.querySelector(".dropzone") : null;
                return dzEl && dzEl.dropzone ? dzEl.dropzone : null;
            }

            function stampable(name) {
                return /\.(pdf|png|jpe?g)$/i.test((name || "").trim());
            }

            function newFiles() {
                var dz = sourceDropzone();
                var list = [];
                if (dz && dz.files) {
                    for (var i = 0; i < dz.files.length; i++) {
                        if (dz.files[i] instanceof File && dz.files[i].status !== "error") { list.push(dz.files[i]); }
                    }
                }
                // the preview shows the first file that can be stamped
                return list.sort(function (a, b) { return stampable(b.name) - stampable(a.name); });
            }

            function savedLink() {
                var cell = sourceCell();
                var links = cell ? Array.prototype.slice.call(cell.querySelectorAll("a[href]")) : [];
                return links.filter(function (a) { return stampable(a.textContent); })[0] || links[0] || null;
            }

            // the file to preview from the upload field: a file just added, or one already saved
            function firstFile() {
                var added = newFiles();
                if (added.length) {
                    return Promise.resolve(added[0]);
                }
                var link = savedLink();
                if (link) {
                    var name = (link.textContent || "").trim();
                    return fetch(link.href, { credentials: "same-origin" }).then(function (r) {
                        return r.ok ? r.blob() : null;
                    }).then(function (b) {
                        return b ? new File([b], name || "file", { type: b.type }) : null;
                    }).catch(function () { return null; });
                }
                return Promise.resolve(null);
            }

            function currentFileName() {
                var added = newFiles();
                if (added.length) { return added[0].name; }
                var link = savedLink();
                return link ? (link.textContent || "").trim() : "";
            }

            function placeAll() {
                placeHandles.forEach(function (place) { place(); });
            }

            // boxes over the logo and the text that the user can drag, their place comes from the server
            function setupHandles(img) {
                placeHandles = [];
                if (!dragInfo) { return; }
                ["logo", "text"].forEach(function (kind) {
                    var item = dragInfo[kind];
                    if (!item) { return; }
                    var h = document.createElement("div");
                    h.className = "fsp-handle" + (kind === "text" ? " fsp-handle-text" : "");
                    h.title = kind === "text" ? msg.element_dragTextHint : msg.element_dragHint;
                    imgEl.appendChild(h);
                    var place = function () {
                        if (!img.offsetWidth || !dragInfo) { return; }
                        var fx = img.offsetWidth / dragInfo.pageW, fy = img.offsetHeight / dragInfo.pageH;
                        var top = dragInfo.origin === "bottomLeft" ? dragInfo.pageH - item.by - item.h : item.by;
                        h.style.left = (img.offsetLeft + item.bx * fx) + "px";
                        h.style.top = (img.offsetTop + top * fy) + "px";
                        h.style.width = Math.max(6, item.w * fx) + "px";
                        h.style.height = Math.max(6, item.h * fy) + "px";
                    };
                    placeHandles.push(place);
                    if (img.complete) { place(); } else { img.addEventListener("load", place); }
                    h.addEventListener("click", function (e) { e.stopPropagation(); });
                    h.addEventListener("pointerdown", function (e) {
                        e.preventDefault();
                        h.setPointerCapture(e.pointerId);
                        h.classList.add("fsp-dragging");
                        var startX = e.clientX, startY = e.clientY, startLeft = parseFloat(h.style.left), startTop = parseFloat(h.style.top);
                        var minL = img.offsetLeft, minT = img.offsetTop;
                        var maxL = img.offsetLeft + img.offsetWidth - h.offsetWidth, maxT = img.offsetTop + img.offsetHeight - h.offsetHeight;
                        var move = function (ev) {
                            h.style.left = Math.min(maxL, Math.max(minL, startLeft + ev.clientX - startX)) + "px";
                            h.style.top = Math.min(maxT, Math.max(minT, startTop + ev.clientY - startY)) + "px";
                        };
                        var up = function () {
                            h.removeEventListener("pointermove", move);
                            h.removeEventListener("pointerup", up);
                            h.removeEventListener("pointercancel", up);
                            h.classList.remove("fsp-dragging");
                            commitDrag(kind, item, img, h);
                        };
                        h.addEventListener("pointermove", move);
                        h.addEventListener("pointerup", up);
                        h.addEventListener("pointercancel", up);
                    });
                });
            }

            // where the logo or the text was dropped becomes its Custom X and Y
            function commitDrag(kind, item, img, h) {
                var leftPx = parseFloat(h.style.left) - img.offsetLeft, topPx = parseFloat(h.style.top) - img.offsetTop;
                var bx = leftPx / img.offsetWidth * dragInfo.pageW;
                var topPts = topPx / img.offsetHeight * dragInfo.pageH;
                var by = dragInfo.origin === "bottomLeft" ? dragInfo.pageH - topPts - item.h : topPts;
                bx = Math.max(0, Math.min(dragInfo.pageW - item.w, bx));
                by = Math.max(0, Math.min(dragInfo.pageH - item.h, by));
                var x = Math.round(bx + item.mx), y = Math.round(by + item.my);
                if (kind === "text") {
                    field("posText").value = "manual";
                    field("textPositionx").value = x;
                    field("textPositiony").value = y;
                } else {
                    field("posImg").value = "manual";
                    field("sourceImgPositionx").value = x;
                    field("sourceImgPositiony").value = y;
                }
                onChange();
            }

            window.addEventListener("resize", placeAll);

            function refresh() {
                if (!opened) { return; }
                var id = ++requestId;
                var s = readControls();
                if (s.addImage !== "true" && s.addText !== "true") {
                    setEmpty(msg.preview_nothingToAdd);
                    showMessage("", false);
                    stage.classList.remove("fsp-loading");
                    return;
                }
                firstFile().then(function (file) {
                    if (id !== requestId) { return; }
                    if (!file) {
                        setEmpty(msg.element_uploadFirst);
                        showMessage("", false);
                        return;
                    }
                    showMessage(msg.element_previewing, false);
                    stage.classList.add("fsp-loading");
                    var fd = new FormData();
                    fd.append("formId", cfg.formId);
                    fd.append("elementId", cfg.elementId);
                    fd.append("settings", serialize(s));
                    fd.append("file", file, file.name);
                    return fetch(cfg.url + "?action=previewUpload", {
                        method: "POST", body: fd, credentials: "same-origin", headers: csrfHeaders()
                    }).then(function (r) {
                        if (!r.ok) { throw new Error("HTTP " + r.status); }
                        return r.json();
                    }).then(function (data) {
                        if (id !== requestId) { return; }
                        if (data.success) {
                            dragInfo = data.drag && !readonly ? data.drag : null;
                            var dragHint = !dragInfo ? "" : (dragInfo.logo && dragInfo.text ? msg.element_dragBothHint : (dragInfo.text ? msg.element_dragTextHint : msg.element_dragHint));
                            showMessage(((data.notes || []).join(" ") + (dragHint ? " " + dragHint : "")).trim(), false);
                            var img = document.createElement("img");
                            img.alt = "";
                            img.src = data.image;
                            img.title = msg.element_zoomHint;
                            img.addEventListener("click", function () {
                                stage.classList.toggle("fsp-zoom");
                                setTimeout(placeAll, 0);
                            });
                            imgEl.innerHTML = "";
                            imgEl.appendChild(img);
                            setupHandles(img);
                            stage.classList.add("fsp-has-img");
                        } else {
                            setEmpty("");
                            showMessage(data.message || msg.preview_error, true);
                        }
                    }).catch(function () {
                        if (id !== requestId) { return; }
                        setEmpty("");
                        showMessage(msg.preview_error, true);
                    }).then(function () {
                        if (id === requestId) { stage.classList.remove("fsp-loading"); }
                    });
                });
            }

            function schedule() {
                clearTimeout(timer);
                timer = setTimeout(refresh, 400);
            }

            function onChange() {
                hidden.value = serialize(readControls());
                updateGroups();
                schedule();
            }

            function restoreSnapshot() {
                hidden.value = snapshot;
                applyToControls(parse(snapshot));
                updateGroups();
            }

            function closeDialog() {
                if (useDialog) {
                    $(dlg).dialog("close");
                } else {
                    dlg.style.display = "none";
                    opened = false;
                }
            }

            function applyAndClose() {
                applying = true;
                closeDialog();
                applying = false;
            }

            function cancelAndClose() {
                restoreSnapshot();
                applying = true;
                closeDialog();
                applying = false;
            }

            function openDialog() {
                snapshot = hidden.value;
                if (useDialog) {
                    // the window can have changed size since the page was opened
                    $(dlg).dialog("option", "width", Math.min(1180, window.innerWidth - 24));
                    $(dlg).dialog("open");
                } else {
                    dlg.style.display = "block";
                    opened = true;
                    refresh();
                }
            }

            if (useDialog) {
                var buttons = readonly ? [] : [
                    { text: msg.element_apply, "class": "form-button btn button", click: applyAndClose },
                    { text: msg.element_cancel, "class": "form-button btn button fsp-secondary", click: cancelAndClose },
                    { text: msg.element_refresh, "class": "form-button btn button fsp-secondary", click: function () { refresh(); } }
                ];
                $(dlg).dialog({
                    autoOpen: false,
                    modal: true,
                    title: msg.element_dialogTitle,
                    width: Math.min(1180, window.innerWidth - 24),
                    draggable: false,
                    resizable: false,
                    closeText: "",
                    dialogClass: "fsp-ui-dialog",
                    position: { my: "center top", at: "center top+5%", of: window },
                    zIndex: 15001,
                    buttons: buttons,
                    open: function () {
                        opened = true;
                        $("body").addClass("stop-scrolling");
                        $(".ui-widget-overlay").off("click").on("click", cancelAndClose);
                        refresh();
                    },
                    close: function () {
                        opened = false;
                        requestId++;
                        $("body").removeClass("stop-scrolling");
                        // closed with the X or Esc counts as cancel
                        if (!applying) { restoreSnapshot(); }
                    }
                });
            }

            // start from what was saved, otherwise from the configured defaults
            var initial = Object.assign({}, cfg.settings || {});
            if (allowCustom) {
                var savedImage = parse(hidden.value).customImage;
                if (savedImage) { initial.customImage = savedImage; }
                dlg.querySelector(".fsp-custom-image").style.display = "";
            }
            applyToControls(initial);
            if (!readonly) {
                hidden.value = serialize(readControls());
            } else {
                dlg.querySelectorAll("input, select").forEach(function (e) { e.disabled = true; });
            }
            updateGroups();
            setEmpty(msg.element_uploadFirst);

            function syncSize(e) {
                if (e.getAttribute("data-k") === "scaleRange") {
                    field("sourceImgScale").value = e.value;
                } else if (e.getAttribute("data-k") === "sourceImgScale") {
                    field("scaleRange").value = Math.min(300, Math.max(5, parseInt(e.value, 10) || 100));
                }
            }

            dlg.querySelectorAll("input[data-k], select[data-k]").forEach(function (e) {
                var handler = function () { syncSize(e); onChange(); };
                e.addEventListener("change", handler);
                e.addEventListener("input", handler);
            });
            dlg.querySelector("[data-file='customImage']").addEventListener("change", function () {
                var input = this, file = input.files && input.files[0];
                if (!file) { return; }
                if (!/^image\/(png|jpeg)$/.test(file.type)) {
                    showMessage(msg.element_customImageInvalid, true);
                    input.value = "";
                    return;
                }
                shrinkImage(file, function (dataUrl) {
                    setCustomImage(dataUrl, file.name);
                    onChange();
                }, function () {
                    showMessage(msg.element_customImageInvalid, true);
                    input.value = "";
                });
            });
            dlg.querySelector(".fsp-custom-clear").addEventListener("click", function (e) {
                e.preventDefault();
                setCustomImage("");
                onChange();
            });
            openBtn.addEventListener("click", openDialog);

            // the button is only there when there is a file to stamp
            function syncVisibility() {
                var name = currentFileName();
                if (name) {
                    fileLabel.textContent = name;
                    root.style.display = "";
                } else {
                    root.style.display = "none";
                    if (opened) { cancelAndClose(); }
                }
            }

            // follow the upload field, it can be ready after this script runs
            var tries = 0;
            var poll = setInterval(function () {
                var dz = sourceDropzone();
                if (dz) {
                    clearInterval(poll);
                    ["addedfile", "removedfile"].forEach(function (ev) {
                        dz.on(ev, function () { setTimeout(syncVisibility, 0); });
                    });
                    syncVisibility();
                } else if (++tries > 40) {
                    clearInterval(poll);
                    syncVisibility();
                }
            }, 250);
            syncVisibility();

            // Joget swaps the page content in place after a save: tidy up the popup that belonged to the old content
            var guard = setInterval(function () {
                if (document.body.contains(root)) { return; }
                clearInterval(guard);
                clearInterval(poll);
                clearTimeout(timer);
                requestId++;
                try { if (useDialog) { $(dlg).dialog("destroy"); } } catch (e) { }
                if (dlg.parentNode) { dlg.parentNode.removeChild(dlg); }
                if (opened && $) { $("body").removeClass("stop-scrolling"); }
            }, 1000);
        })();
    </script>
</#if>
