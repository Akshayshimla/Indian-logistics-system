#!/usr/bin/env python3
import os
import re
from datetime import datetime

# Configuration
AUTHOR = "Akshay Kumar Chauhan"
COPYRIGHT_YEAR = "2025"
PROJECT_NAME = "INLS - Indian Logistics System"
VERSION = "1.0.0"

# File extensions to process
FILE_EXTENSIONS = ('.kt', '.xml', '.gradle', '.kts')

# Header templates
KT_HEADER = """/**
 * @file {filename}
 * @brief {description}
 *
 * @author {author}
 * @date Created: {created_date}
 * @last_modified {modified_date}
 * @version {version}
 *
 * @copyright (c) {copyright_year} {project_name}. All rights reserved.
 */
"""

XML_HEADER = """<!--
  @file {filename}
  @brief {description}

  @author {author}
  @date Created: {created_date}
  @last_modified {modified_date}
  @version {version}

  @copyright (c) {copyright_year} {project_name}. All rights reserved.
-->
"""

GRADLE_HEADER = """/*
 * @file {filename}
 * @brief {description}
 *
 * @author {author}
 * @date Created: {created_date}
 * @last_modified {modified_date}
 * @version {version}
 *
 * @copyright (c) {copyright_year} {project_name}. All rights reserved.
 */
"""

def get_file_description(filepath):
    """Generate a description based on the file path and name."""
    base_name = os.path.basename(filepath)
    name_without_ext = os.path.splitext(base_name)[0]
    description = name_without_ext.replace('_', ' ').title()
    return description

def process_file(filepath):
    """Process a single file to add or update the header."""
    with open(filepath, 'r', encoding='utf-8') as f:
        content = f.read()
    
    # Skip if file already has a header
    if any(tag in content[:500] for tag in ['@file', '@author', '@date']):
        print(f"Skipping (header exists): {filepath}")
        return False
    
    # Get file stats
    stats = os.stat(filepath)
    created_date = datetime.fromtimestamp(stats.st_ctime).strftime('%d/%m/%Y')
    modified_date = datetime.fromtimestamp(stats.st_mtime).strftime('%d/%m/%Y')
    
    # Prepare template variables
    template_vars = {
        'filename': os.path.basename(filepath),
        'description': get_file_description(filepath),
        'author': AUTHOR,
        'created_date': created_date,
        'modified_date': modified_date,
        'version': VERSION,
        'copyright_year': COPYRIGHT_YEAR,
        'project_name': PROJECT_NAME
    }
    
    # Choose the right template
    if filepath.endswith('.kt'):
        header = KT_HEADER.format(**template_vars)
    elif filepath.endswith(('.gradle', '.kts')):
        header = GRADLE_HEADER.format(**template_vars)
    else:  # XML
        header = XML_HEADER.format(**template_vars)
    
    # Insert header after package declaration for Kotlin files
    if filepath.endswith('.kt'):
        package_match = re.search(r'^package\s+[\w.]+;?\s*$', content, re.MULTILINE)
        if package_match:
            package_end = package_match.end()
            new_content = content[:package_end] + '\n\n' + header + content[package_end:]
        else:
            new_content = header + '\n\n' + content
    else:
        new_content = header + '\n' + content
    
    # Write the file if content changed
    if new_content != content:
        with open(filepath, 'w', encoding='utf-8') as f:
            f.write(new_content)
        print(f"Updated: {filepath}")
        return True
    
    return False

def main():
    project_root = os.path.dirname(os.path.abspath(__file__))
    files_updated = 0
    
    for root, _, files in os.walk(project_root):
        # Skip build and hidden directories
        if any(part.startswith('.') or part == 'build' for part in root.split(os.sep)):
            continue
            
        for file in files:
            if file.endswith(FILE_EXTENSIONS):
                filepath = os.path.join(root, file)
                try:
                    if process_file(filepath):
                        files_updated += 1
                except Exception as e:
                    print(f"Error processing {filepath}: {str(e)}")
    
    print(f"\nProcess completed. {files_updated} files were updated.")

if __name__ == "__main__":
    main()