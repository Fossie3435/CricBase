package uk.org.cricbase.Ground;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 *
 * @author Benjamin
 */
@RestController
@RequestMapping("/grounds")
public class GroundController {
    @Autowired
    private GroundService groundService;
    
}
