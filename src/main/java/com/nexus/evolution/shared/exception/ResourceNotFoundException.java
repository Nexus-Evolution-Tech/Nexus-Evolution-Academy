package com.nexus.evolution.shared.exception;

public class ResourceNotFoundException extends BusinessException {
    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	public ResourceNotFoundException(String resource, Object id) {
        super(resource + " não encontrado. Id: " + id);
    }
}

