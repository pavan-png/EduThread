package com.forumfrontier.service;

import com.forumfrontier.model.Resource;
import com.forumfrontier.model.User;
import com.forumfrontier.repository.ResourceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class ResourceService {

    @Autowired private ResourceRepository resourceRepository;

    public List<Resource> getAllApprovedResources() {
        return resourceRepository.findByApprovedTrue();
    }

    public Page<Resource> getApprovedResources(int page, int size) {
        return resourceRepository.findByApprovedTrue(PageRequest.of(page, size));
    }

    public Optional<Resource> findById(Long id) {
        return resourceRepository.findById(id);
    }

    public List<Resource> searchResources(String query) {
        return resourceRepository.searchResources(query);
    }

    @Transactional
    public Resource createResource(Resource resource, User uploader) {
        resource.setUploadedBy(uploader);
        resource.setApproved(false);
        return resourceRepository.save(resource);
    }

    @Transactional
    public Resource approveResource(Long id) {
        Resource resource = resourceRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Resource not found"));
        resource.setApproved(true);
        return resourceRepository.save(resource);
    }

    @Transactional
    public void deleteResource(Long id) {
        resourceRepository.deleteById(id);
    }

    @Transactional
    public Resource incrementDownload(Long id) {
        Resource resource = resourceRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Resource not found"));
        resource.setDownloadCount(resource.getDownloadCount() + 1);
        return resourceRepository.save(resource);
    }

    public List<Resource> getAllResources() {
        return resourceRepository.findAll();
    }
}
