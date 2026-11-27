(function () {
    "use strict";

    function normalize(value) {
        return value.toLocaleLowerCase().normalize("NFD").replace(/[\u0300-\u036f]/g, "");
    }

    function csvCell(value) {
        var safeValue = String(value).replace(/^[\t\r ]*[=+\-@]/, "'$&");
        return '"' + safeValue.replace(/"/g, '""') + '"';
    }

    function exportTable(rows, columns) {
        var header = columns.map(function (column) {
            return csvCell(column.label);
        });
        var records = rows.map(function (row) {
            return columns.map(function (column) {
                var cell = row.cells[column.index];
                if (!cell || cell.querySelector("img")) {
                    return csvCell("");
                }
                var content = cell.cloneNode(true);
                content.querySelectorAll("a, button, form").forEach(function (control) {
                    control.remove();
                });
                return csvCell(content.textContent.trim().replace(/\s+/g, " "));
            });
        });
        var csv = "\uFEFF" + [header].concat(records).map(function (record) {
            return record.join(";");
        }).join("\r\n");
        var blob = new Blob([csv], { type: "text/csv;charset=utf-8" });
        var objectUrl = URL.createObjectURL(blob);
        var title = document.querySelector("main h1");
        var fileName = normalize(title ? title.textContent.trim() : "flotte")
            .replace(/[^a-z0-9]+/g, "-").replace(/^-|-$/g, "") || "flotte";
        var download = document.createElement("a");
        download.href = objectUrl;
        download.download = fileName + "-" + new Date().toISOString().slice(0, 10) + ".csv";
        document.body.appendChild(download);
        download.click();
        download.remove();
        window.setTimeout(function () {
            URL.revokeObjectURL(objectUrl);
        }, 1000);
    }

    function setupActiveNavigation() {
        var currentPath = window.location.pathname.replace(/\/+$/, "") || "/";
        document.querySelectorAll(".navbar-nav .nav-link").forEach(function (link) {
            var linkPath = new URL(link.href, window.location.origin).pathname.replace(/\/+$/, "") || "/";
            var active = currentPath === linkPath || currentPath.indexOf(linkPath + "/") === 0;
            if (active) {
                link.classList.add("active");
                link.setAttribute("aria-current", "page");
            }
        });

        var menu = document.getElementById("menu");
        if (menu && window.bootstrap) {
            menu.querySelectorAll(".nav-link").forEach(function (link) {
                link.addEventListener("click", function () {
                    if (menu.classList.contains("show")) {
                        window.bootstrap.Collapse.getOrCreateInstance(menu).hide();
                    }
                });
            });
        }
    }

    function setupTableFilters() {
        document.querySelectorAll(".table-responsive").forEach(function (wrapper, index) {
            var table = wrapper.querySelector("table");
            var body = table && table.tBodies.length ? table.tBodies[0] : null;
            if (!body) {
                return;
            }

            var rows = Array.prototype.filter.call(body.rows, function (row) {
                return !Array.prototype.some.call(row.cells, function (cell) {
                    return cell.colSpan > 1;
                });
            });
            if (!rows.length) {
                return;
            }
            var searchableRows = rows.map(function (row) {
                var text = Array.prototype.map.call(row.cells, function (cell) {
                    var content = cell.cloneNode(true);
                    content.querySelectorAll("a, button, form").forEach(function (control) {
                        control.remove();
                    });
                    return content.textContent;
                }).join(" ");
                return { element: row, text: normalize(text) };
            });

            var toolbar = document.createElement("div");
            toolbar.className = "table-filter-toolbar";
            toolbar.setAttribute("role", "search");

            var field = document.createElement("div");
            field.className = "table-filter-field";
            var input = document.createElement("input");
            input.className = "form-control table-filter-input";
            input.type = "search";
            input.id = "table-filter-" + index;
            input.placeholder = "Filtrer cette page…";
            input.setAttribute("aria-label", "Filtrer les lignes affichées dans ce tableau");
            input.setAttribute("autocomplete", "off");
            field.appendChild(input);

            var count = document.createElement("span");
            count.className = "table-filter-count";
            count.setAttribute("aria-live", "polite");
            count.setAttribute("aria-atomic", "true");
            var actions = document.createElement("div");
            actions.className = "table-filter-actions";
            var exportButton = document.createElement("button");
            exportButton.className = "btn btn-sm btn-outline-secondary table-export-button";
            exportButton.type = "button";
            exportButton.textContent = "Exporter CSV";
            exportButton.setAttribute("aria-label", "Exporter les lignes visibles en fichier CSV");
            var headers = table.tHead && table.tHead.rows.length
                ? Array.prototype.slice.call(table.tHead.rows[0].cells) : [];
            var columns = headers.reduce(function (included, cell, cellIndex) {
                var label = cell.textContent.trim();
                var isAction = !label || /^(actions?)$/i.test(label) || /^photo$/i.test(label);
                if (!isAction) {
                    included.push({ index: cellIndex, label: label });
                }
                return included;
            }, []);
            exportButton.disabled = columns.length === 0;
            actions.appendChild(count);
            actions.appendChild(exportButton);
            toolbar.appendChild(field);
            toolbar.appendChild(actions);

            var emptyMessage = document.createElement("p");
            emptyMessage.className = "table-filter-empty";
            emptyMessage.textContent = "Aucun résultat sur cette page.";
            emptyMessage.hidden = true;

            wrapper.parentNode.insertBefore(toolbar, wrapper);
            wrapper.parentNode.insertBefore(emptyMessage, wrapper.nextSibling);

            function applyFilter() {
                var query = normalize(input.value.trim());
                var visibleCount = 0;
                searchableRows.forEach(function (row) {
                    var visible = !query || row.text.indexOf(query) !== -1;
                    row.element.classList.toggle("table-filter-hidden", !visible);
                    visibleCount += visible ? 1 : 0;
                });
                count.textContent = visibleCount + " / " + rows.length + " affiché" +
                    (rows.length > 1 ? "s" : "");
                exportButton.disabled = visibleCount === 0 || columns.length === 0;
                emptyMessage.hidden = visibleCount !== 0;
            }

            input.addEventListener("input", applyFilter);
            exportButton.addEventListener("click", function () {
                var visibleRows = rows.filter(function (row) {
                    return !row.classList.contains("table-filter-hidden");
                });
                if (visibleRows.length) {
                    exportTable(visibleRows, columns);
                }
            });
            applyFilter();
        });
    }

    function formState(fields) {
        return Array.prototype.map.call(fields, function (field) {
            if (field.type === "checkbox" || field.type === "radio") {
                return field.name + ":" + field.checked;
            }
            if (field.type === "file") {
                return field.name + ":" + Array.prototype.map.call(field.files, function (file) {
                    return file.name + ":" + file.size + ":" + file.lastModified;
                }).join(",");
            }
            return field.name + ":" + field.value;
        }).join("|");
    }

    function setupForms() {
        var dirtyForms = new Set();
        document.querySelectorAll("form").forEach(function (form) {
            var fields = form.querySelectorAll(
                'input:not([type="hidden"]):not([type="submit"]):not([type="button"]):not([type="reset"]), select, textarea'
            );
            var trackableFields = Array.prototype.filter.call(fields, function (field) {
                return !field.disabled && field.name;
            });
            var initialState = formState(trackableFields);

            if (trackableFields.length && !form.querySelector('[name="recherche"]')) {
                function updateDirtyState() {
                    if (formState(trackableFields) !== initialState) {
                        dirtyForms.add(form);
                    } else {
                        dirtyForms.delete(form);
                    }
                }
                form.addEventListener("input", updateDirtyState);
                form.addEventListener("change", updateDirtyState);
            }

            form.addEventListener("submit", function (event) {
                if (event.defaultPrevented) {
                    return;
                }
                dirtyForms.delete(form);
                var submitter = event.submitter || form.querySelector('button[type="submit"], input[type="submit"], button:not([type])');
                if (!submitter || submitter.disabled || submitter.dataset.loading === "true") {
                    return;
                }
                submitter.dataset.loading = "true";
                submitter.setAttribute("aria-busy", "true");
                submitter.disabled = true;
                var spinner = document.createElement("span");
                spinner.className = "spinner-border spinner-border-sm me-2";
                spinner.setAttribute("aria-hidden", "true");
                submitter.prepend(spinner);
            });
        });

        window.addEventListener("beforeunload", function (event) {
            if (dirtyForms.size) {
                event.preventDefault();
                event.returnValue = "";
            }
        });

        window.addEventListener("pageshow", function () {
            document.querySelectorAll('[data-loading="true"]').forEach(function (button) {
                button.disabled = false;
                button.removeAttribute("aria-busy");
                delete button.dataset.loading;
                var spinner = button.querySelector(".spinner-border");
                if (spinner) {
                    spinner.remove();
                }
            });
        });
    }

    function setupPhotoPreviews() {
        document.querySelectorAll('.photo-upload-panel input[type="file"]').forEach(function (input) {
            input.addEventListener("change", function () {
                var file = input.files && input.files[0];
                if (!file || !file.type || file.type.indexOf("image/") !== 0) {
                    return;
                }

                var panel = input.closest(".photo-upload-panel");
                var preview = panel.querySelector(".photo-upload-preview");
                if (!preview) {
                    preview = document.createElement("div");
                    preview.className = "photo-upload-preview";
                    var image = document.createElement("img");
                    image.alt = "Aperçu de la photo sélectionnée";
                    var caption = document.createElement("span");
                    preview.appendChild(image);
                    preview.appendChild(caption);
                    panel.insertBefore(preview, input);
                }

                var imageElement = preview.querySelector("img");
                var captionElement = preview.querySelector("span");
                if (input.dataset.previewUrl) {
                    URL.revokeObjectURL(input.dataset.previewUrl);
                }
                input.dataset.previewUrl = URL.createObjectURL(file);
                imageElement.src = input.dataset.previewUrl;
                captionElement.textContent = "Aperçu de la nouvelle photo";
                preview.dataset.preview = "new";
            });
        });
    }

    function setupDismissibleSuccessMessages() {
        document.querySelectorAll(".alert.alert-success[role='status']").forEach(function (alert) {
            if (alert.querySelector(".btn-close")) {
                return;
            }
            alert.classList.add("alert-dismissible", "fade", "show");
            var close = document.createElement("button");
            close.type = "button";
            close.className = "btn-close";
            close.setAttribute("aria-label", "Fermer le message");
            close.addEventListener("click", function () {
                alert.classList.remove("show");
                window.setTimeout(function () {
                    alert.remove();
                }, 180);
            });
            alert.appendChild(close);
        });
    }

    document.addEventListener("DOMContentLoaded", function () {
        setupActiveNavigation();
        setupTableFilters();
        setupForms();
        setupPhotoPreviews();
        setupDismissibleSuccessMessages();
    });
}());
