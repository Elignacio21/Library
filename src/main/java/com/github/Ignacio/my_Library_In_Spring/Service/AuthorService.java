package com.github.Ignacio.my_Library_In_Spring.Service;

import com.github.Ignacio.my_Library_In_Spring.DTOs.author.AuthorRequest;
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

import java.util.List;
import java.util.Map;

/**
 * Service class for managing authors in the library system.
 * Implements the AuthorServiceInterface to provide CRUD operations for authors.
 */
@Service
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
     * Applies a patch to an Author entity based on the provided key-value pair.
     *
     * @param author the Author entity to be patched
     * @param key the field name to be updated
     * @param value the new value for the specified field
     * @throws IllegalArgumentException if the specified field is not found
     */
    private void applyPatch(Author author,String key,Object value){
        switch (key){
            case "name" : if(value instanceof String){
                author.setName((String) value);
            }break;

            case "biography": if (value instanceof String){
                author.setBiography((String) value);
            }break;

            case "nationality": if(value instanceof String){
                author.setNationality((String) value);
            }break;

            default: throw  new IllegalArgumentException("Field "+key +"not found");
        }
    }

    /**
     * Patches an existing author by their ID with the provided updates.
     *
     * @param id the ID of the author to patch
     * @param updates a map containing the fields to be updated and their new values
     * @return an AuthorResponse object representing the patched author
     * @throws NotFoundException if the author with the specified ID is not found
     */
    @Override
    public AuthorResponse patchAuthorById(Long id, Map<String,Object> updates) {
        logger.info("entering method patchAuthorById with id {}",id);
        Author target = repoAuthor.findById(id).map(author -> {
            updates.forEach((key,value) -> {
                applyPatch(author,key,value);
            });
            return repoAuthor.save(author);
        }).orElseThrow(()-> {
            logger.error("author with id {} not found for parching",id);
            return new NotFoundException("Author with id "+id+" not found for update");
        });
        logger.info("author with id {} patching successfully",id);
        return mapper.toAuthorResponse(target);
    }

    /**
     * Patches an existing author by their name with the provided updates.
     *
     * @param name the name of the author to patch
     * @param updates a map containing the fields to be updated and their new values
     * @return an AuthorResponse object representing the patched author
     * @throws NotFoundException if the author with the specified name is not found
     */
    @Override
    public AuthorResponse patchAuthorByName(String name,Map<String,Object> updates) {
        logger.info("entering to method patchAuthorByName with name {}",name);
        Author target = repoAuthor.findByName(name).map(author -> {
            updates.forEach((key,value) -> {
                applyPatch(author,key,value);
            });
            return repoAuthor.save(author);
        }).orElseThrow(()-> {
            logger.error("author with name {} not found for patching",name);
            return new NotFoundException("Author with name "+name+" not found for update");
        });
        logger.info("author with name {} patching successfully",name);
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
