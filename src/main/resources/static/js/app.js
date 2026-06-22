(function () {
    function updateMeasurementIndices(container) {
        const rows = container.querySelectorAll('[data-measurement-row]');
        rows.forEach((row, rowIndex) => {
            row.dataset.rowIndex = rowIndex;
            row.querySelectorAll('[data-field-name]').forEach((field) => {
                const baseName = field.dataset.fieldName;
                field.name = `measurements[${rowIndex}].${baseName}`;
                field.id = `${baseName}-${rowIndex}`;
            });
            row.querySelectorAll('label[data-field-label]').forEach((label) => {
                const baseField = label.dataset.fieldLabel;
                label.setAttribute('for', `${baseField}-${rowIndex}`);
            });
        });
    }

    function wireMeasurementRows() {
        const container = document.querySelector('[data-measurement-container]');
        const template = document.querySelector('[data-measurement-template]');
        const addButton = document.querySelector('[data-add-measurement]');

        if (!container || !template || !addButton) {
            return;
        }

        addButton.addEventListener('click', () => {
            const fragment = template.content.cloneNode(true);
            const row = fragment.querySelector('[data-measurement-row]');
            container.appendChild(fragment);
            updateMeasurementIndices(container);
            row.querySelector('input, button')?.focus?.();
        });

        container.addEventListener('click', (event) => {
            const removeButton = event.target.closest('[data-remove-measurement]');
            if (!removeButton) {
                return;
            }
            const row = removeButton.closest('[data-measurement-row]');
            if (row && container.children.length > 1) {
                row.remove();
                updateMeasurementIndices(container);
            }
        });

        updateMeasurementIndices(container);
    }

    document.addEventListener('DOMContentLoaded', wireMeasurementRows);
})();
