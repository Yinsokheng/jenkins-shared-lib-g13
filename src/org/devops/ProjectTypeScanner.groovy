package org.devops

class ProjectTypeScanner implements Serializable {
    private final def steps

    ProjectTypeScanner(steps) {
        this.steps = steps
    }

    // Run inside the checked-out project (or inside dir('subproject')).
    Map scan() {
        if (steps.fileExists('package.json')) {
            Map pkg = steps.readJSON(file: 'package.json', returnPojo: true)
            boolean react = ['dependencies', 'devDependencies', 'peerDependencies'].any {
                pkg[it] instanceof Map && pkg[it].containsKey('react')
            }
            String declared = (pkg.packageManager ?: '').toString().tokenize('@')[0]
            String manager = declared ?: (steps.fileExists('yarn.lock') ? 'yarn' : 'npm')
            return [type: react ? 'react' : 'node', runtime: 'node', tool: manager]
        }

        for (String file in ['pom.xml', 'build.gradle', 'build.gradle.kts']) {
            if (steps.fileExists(file)) {
                String manifest = steps.readFile(file: file)
                boolean spring = manifest.contains('org.springframework')
                return [type: spring ? 'spring' : 'java', runtime: 'jvm',
                        tool: file == 'pom.xml' ? 'maven' : 'gradle']
            }
        }
        return [type: 'unknown', runtime: 'unknown', tool: 'unknown']
    }
}
