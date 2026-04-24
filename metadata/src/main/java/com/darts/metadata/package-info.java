/**
 * Metadata module — shared constants, value objects, exception hierarchy,
 * base DTOs, and project-wide cross-cutting concerns for the
 * Set-Aside Application.
 *
 * <h2>Package structure</h2>
 * <ul>
 *   <li>{@code com.darts.metadata.constants} — {@link com.darts.metadata.constants.AppConstants}
 *       and {@link com.darts.metadata.constants.ErrorCodes}: all magic strings and
 *       numeric literals in one place.</li>
 *   <li>{@code com.darts.metadata.exception} — {@link com.darts.metadata.exception.ApplicationException}
 *       base class plus {@link com.darts.metadata.exception.ResourceNotFoundException}
 *       and {@link com.darts.metadata.exception.ValidationException} subtypes.</li>
 *   <li>{@code com.darts.metadata.dto} — {@link com.darts.metadata.dto.BaseResponseDto},
 *       {@link com.darts.metadata.dto.ErrorResponseDto}, and
 *       {@link com.darts.metadata.dto.PagedResponseDto}: uniform API envelope types.</li>
 * </ul>
 *
 * <p><strong>Dependency rule:</strong> this module has zero intra-project
 * runtime dependencies.  Every other module may depend on it; it must
 * never depend on {@code :core} or {@code :web} to prevent circular
 * references.
 */
package com.darts.metadata;
