
const contactForm = document.getElementById('contact-form');

if (contactForm) {
    const feedback = document.getElementById('respuesta');
    const submitButton = contactForm.querySelector('button[type="submit"]');
    const buttonLabel = submitButton.querySelector('.button-label');
    const contactUrl = contactForm.dataset.contactUrl || contactForm.action;
    const csrfToken = document.querySelector('meta[name="_csrf"]')?.content;
    const csrfHeader = document.querySelector('meta[name="_csrf_header"]')?.content;
    const fields = ['name', 'email', 'message'];

    const showFeedback = (message, type = 'info') => {
        feedback.textContent = message;
        feedback.classList.remove('text-emerald-400', 'text-rose-400', 'text-slate-300');
        feedback.classList.add(type === 'success' ? 'text-emerald-400' : type === 'error' ? 'text-rose-400' : 'text-slate-300');
    };

    const clearFieldErrors = () => {
        fields.forEach((field) => {
            const input = contactForm.elements[field];
            const error = document.getElementById(`${field}-error`);
            if (error) error.textContent = '';
            if (input) input.removeAttribute('aria-invalid');
        });
    };

    const showFieldErrors = (errors = {}) => {
        let firstInvalidField = null;
        Object.entries(errors).forEach(([field, message]) => {
            const input = contactForm.elements[field];
            const error = document.getElementById(`${field}-error`);
            if (!input || !error) return;
            error.textContent = Array.isArray(message) ? message[0] : String(message);
            input.setAttribute('aria-invalid', 'true');
            firstInvalidField ??= input;
        });
        firstInvalidField?.focus();
    };

    const readJson = async (response) => {
        const contentType = response.headers.get('content-type') || '';
        if (!contentType.includes('application/json')) return null;
        try {
            return await response.json();
        } catch {
            return null;
        }
    };

    contactForm.addEventListener('submit', async (event) => {
        event.preventDefault();
        clearFieldErrors();
        showFeedback('Enviando…');

        if (!contactForm.reportValidity()) {
            showFeedback('Revisa los campos indicados antes de enviar.', 'error');
            return;
        }

        submitButton.disabled = true;
        buttonLabel.textContent = 'Enviando…';

        try {
            const headers = { Accept: 'application/json' };
            if (csrfToken && csrfHeader) headers[csrfHeader] = csrfToken;

            const response = await fetch(contactUrl, {
                method: 'POST',
                headers,
                body: new FormData(contactForm),
                credentials: 'same-origin',
            });
            const result = await readJson(response);

            if (response.ok && result?.success === true) {
                showFeedback(result.data?.response || 'Tu mensaje se ha enviado correctamente.', 'success');
                contactForm.reset();
                return;
            }

            const apiError = result?.error;
            const errorMessage = apiError?.message;
            const details = apiError?.details;

            if (response.status === 400 && apiError?.code === 'VALIDATION_ERROR') {
                showFieldErrors(details || {});
                showFeedback(errorMessage || 'Revisa los campos del formulario.', 'error');
            } else if (response.status === 403) {
                showFeedback('La sesión del formulario ha caducado o la petición no ha superado la protección CSRF. Recarga la página e inténtalo de nuevo.', 'error');
            } else if (response.status === 429) {
                showFeedback(errorMessage || 'Has enviado demasiados mensajes. Inténtalo de nuevo más tarde.', 'error');
            } else if (response.status >= 500) {
                showFeedback('No se ha podido guardar el mensaje por un error del servidor. Inténtalo más tarde.', 'error');
            } else {
                showFeedback(errorMessage || 'No se ha podido enviar el mensaje. Revisa los datos e inténtalo de nuevo.', 'error');
            }
        } catch (error) {
            console.error('Error enviando el formulario de contacto:', error);
            showFeedback('No se ha podido conectar con el servidor. Comprueba tu conexión e inténtalo de nuevo.', 'error');
        } finally {
            submitButton.disabled = false;
            buttonLabel.textContent = 'Enviar mensaje';
        }
    });

    fields.forEach((field) => {
        const input = contactForm.elements[field];
        input?.addEventListener('input', () => {
            const error = document.getElementById(`${field}-error`);
            if (error) error.textContent = '';
            input.removeAttribute('aria-invalid');
        });
    });
}
