package com.github.Ignacio.my_Library_In_Spring.Service;

import com.github.Ignacio.my_Library_In_Spring.DTOs.author.AuthorRequest;
import com.github.Ignacio.my_Library_In_Spring.DTOs.author.AuthorPatchRequest;
import com.github.Ignacio.my_Library_In_Spring.DTOs.author.AuthorResponse;
import com.github.Ignacio.my_Library_In_Spring.DTOs.Mapper;
import com.github.Ignacio.my_Library_In_Spring.Entity.Author;
import com.github.Ignacio.my_Library_In_Spring.HandlingError.customException.ConflictException;
import com.github.Ignacio.my_Library_In_Spring.HandlingError.customException.NotAuthorAvailableException;
import com.github.Ignacio.my_Library_In_Spring.HandlingError.customException.NotFoundException;
import com.github.Ignacio.my_Library_In_Spring.Repository.RepositoryAuthor;
import com.github.Ignacio.my_Library_In_Spring.Repository.RepositoryBook;
import com.github.Ignacio.my_Library_In_Spring.Repository.RepositoryLoan;
import com.github.Ignacio.my_Library_In_Spring.Service.interfaces.AuthorServiceInterface;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service class for managing authors in the library system.
 * Implements the AuthorServiceInterface to provide CRUD operations for authors.
 */
@Service
@Transactional(readOnly = true)
public class AuthorService implements AuthorServiceInterface {

    private static final Logger logger = LoggerFactory.getLogger(AuthorService.class);

    @Autowired
    private RepositoryAuthor repoAuthor;

    @Autowired
    private RepositoryBook repoBook;

    @Autowired
    private Mapper mapper;

    /**
     * Retrieves all authors from the repository.
     *
     * @return a list of AuthorResponse objects representing all authors
     * @throws NotAuthorAvailableException if no authors are available
     */
    @Override
    public List<AuthorResponse> getAllAuthors(){
        logger.info("entering to method getAllAuthors");
        List<AuthorResponse> list = repoAuthor.findAll()
                .stream()
                .map(elem -> mapper.toAuthorResponse(elem)).toList();

        if(list.isEmpty()){
            logger.warn("there are not books show");
            throw new NotAuthorAvailableException("there are not authors available");
        }
        logger.info("authors Retrieved: {} ",list);
        return list;
    }


    /**
     * Retrieves an author by their ID.
     *
     * @param id the ID of the author to retrieve
     * @return an AuthorResponse object representing the author
     * @throws NotFoundException if the author with the specified ID is not found
     */
    @Override
    public AuthorResponse getAuthorById(Long id) {
        logger.info("entering to method getAuthorById with id: {}",id);
        Author target = repoAuthor.findById(id).orElseThrow(
                () -> {
                    logger.error("author with id: {} not found",id);
                    return new NotFoundException("Author with id "+id+ " not found");
                });

        logger.info("author found: {}",target.getName());
        return mapper.toAuthorResponse(target);
    }

    /**
     * Retrieves an author by their name.
     *
     * @param name the name of the author to retrieve
     * @return an AuthorResponse object representing the author
     * @throws NotFoundException if the author with the specified name is not found
     */
    @Override
    public AuthorResponse getAuthorByName(String name) {
        logger.info("entering to method getAuthorByName with name: {}",name);
        Author target = repoAuthor.findByName(name).orElseThrow(
                () -> {
                    logger.error("author with name: {} not found",name);
                    return new NotFoundException("Author with name "+name+ " not found");
                });
        logger.info("author found : {}",target.getName());
        return mapper.toAuthorResponse(target);
    }

    /**
     * Creates a new author in the repository.
     *
     * @param request the AuthorRequest object containing author details
     * @return an AuthorResponse object representing the created author
     */
    @Override
    @Transactional
    public AuthorResponse post(AuthorRequest request) {
        logger.info("entering to method post");
        Author input = mapper.toEntityAuthor(request);
        logger.debug("save new author with name: {}",input.getName());
        repoAuthor.save(input);
        return  mapper.toAuthorResponse(input);

    }

    /**
     * Updates an existing author by their ID.
     *
     * @param id the ID of the author to update
     * @param request the AuthorRequest object containing updated author details
     * @return an AuthorResponse object representing the updated author
     * @throws NotFoundException if the author with the specified ID is not found
     */
    @Override
    @Transactional
    public AuthorResponse putAuthorById(Long id,AuthorRequest request) {
        logger.info("entering to method putAuthorById with id: {}",id);
        Author target = repoAuthor.findById(id).orElseThrow(
                ()->{
                    logger.error("author with id {} not found",id);
                    return new NotFoundException("Author with id "+id+" not found for update");
                } );

        target.setBiography(request.getBiography());
        target.setName(request.getName());
        target.setNationality(request.getNationality());

        repoAuthor.save(target);
        logger.info("author with id {} update successfully",id);
        return mapper.toAuthorResponse(target);
    }

    /**
     * Updates an existing author by their name.
     *
     * @param name the name of the author to update
     * @param request the AuthorRequest object containing updated author details
     * @return an AuthorResponse object representing the updated author
     * @throws NotFoundException if the author with the specified name is not found
     */
    @Override
    @Transactional
    public AuthorResponse putAuthorByName(String name,AuthorRequest request) {
        logger.info("entering to method putAuthorByName with name {}",name);
        Author target = repoAuthor.findByName(name).orElseThrow(
                ()->{
                    logger.error("author with name {} not found",name);
                    return new NotFoundException("Author with name "+name+" not found for update");
                } );

        target.setBiography(request.getBiography());
        target.setName(request.getName());
        target.setNationality(request.getNationality());

        repoAuthor.save(target);
        logger.info("author with name {} update successfully",name);
        return mapper.toAuthorResponse(target);
    }

    /**
     * Applies the supplied optional fields to an author entity.
     *
     * @param author the Author entity to be patched
     * @param updates the optional author fields to apply
     */
    private void applyPatch(Author author, AuthorPatchRequest updates) {
        if (updates.getName() != null) {
            author.setName(updates.getName());
        }
        if (updates.getBiography() != null) {
            author.setBiography(updates.getBiography());
        }
        if (updates.getNationality() != null) {
            author.setNationality(updates.getNationality());
        }
    }

    /**
     * Patches an existing author by their ID with the provided updates.
     *
     * @param id the ID of the author to patch
     * @param updates the optional fields to be updated
     * @return an AuthorResponse object representing the patched author
     * @throws NotFoundException if the author with the specified ID is not found
     */
    @Override
    @Transactional
    public AuthorResponse patchAuthorById(Long id, AuthorPatchRequest updates) {
        logger.info("entering method patchAuthorById with id {}", id);
        Author author = repoAuthor.findById(id).orElseThrow(() -> {
            logger.error("author with id {} not found for patching", id);
            return new NotFoundException("Author with id " + id + " not found for update");
        });
        applyPatch(author, updates);
        Author target = repoAuthor.save(author);
        logger.info("author with id {} patching successfully", id);
        return mapper.toAuthorResponse(target);
    }

    /**
     * Patches an existing author by their name with the provided updates.
     *
     * @param name the name of the author to patch
     * @param updates the optional fields to be updated
     * @return an AuthorResponse object representing the patched author
     * @throws NotFoundException if the author with the specified name is not found
     */
    @Override
    @Transactional
    public AuthorResponse patchAuthorByName(String name, AuthorPatchRequest updates) {
        logger.info("entering to method patchAuthorByName with name {}", name);
        Author author = repoAuthor.findByName(name).orElseThrow(() -> {
            logger.error("author with name {} not found for patching", name);
            return new NotFoundException("Author with name " + name + " not found for update");
        });
        applyPatch(author, updates);
        Author target = repoAuthor.save(author);
        logger.info("author with name {} patching successfully", name);
        return mapper.toAuthorResponse(target);
    }

    /**
     * Deletes an author by their ID.
     *
     * @param id the ID of the author to delete
     * @return true if the author was successfully deleted
     * @throws NotFoundException if the author with the specified ID is not found
     */
    @Override
    @Transactional
    public boolean deleteAuthorById(Long id) {

        if(repoBook.existsByAuthorId(id)){
            throw new ConflictException("Author with id: " + id + " has associated books and cannot be deleted");
        }

        logger.info("entering method deleteAuthorById with id {}",id);
        return repoAuthor.findById(id).map(author -> {
            repoAuthor.delete(author);
            logger.info("author with id {} deleted successfully",id);
            return true;
        }).orElseThrow(() -> {
            logger.error("author with id {} not found for delete",id);
            return new NotFoundException("Book not with id: "+id+" not deleted");
        });
    }

    /**
     * Retrieves a list of authors by their nationality
     * @param nationality the nationality to filter authors by
     * @return a list of AuthorResponse objects representing authors with the specified
     */
    public List<AuthorResponse> getUsersByNationality(String nationality){
        logger.info("Fetching authors with nationality '{}'", nationality);

        List<AuthorResponse> response = repoAuthor.findAuthorByNationality(nationality)
                .stream()
                .map(mapper::toAuthorResponse)
                .toList();

        if(response.isEmpty()){
            logger.warn("No authors found with nationality '{}'", nationality);
            throw new NotFoundException("Not found author with nationality: "+nationality);
        } else {
            logger.debug("Found {} authors with nationality '{}'", response.size(), nationality);
        }

        return response;
    }
}
