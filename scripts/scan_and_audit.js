const fs = require('fs');
const path = require('path');

const ROOT_DIR = path.resolve(__dirname, '..');
const SERVICES = [
  'admin-service',
  'cart-service',
  'coupon-service',
  'course-service',
  'instructor-service',
  'notification-service',
  'order-service',
  'payment-service',
  'review-service',
  'user-service',
  'wishlist-service'
];

// Helper to recursively find files
function findFiles(dir, filterRegex, fileList = []) {
  if (!fs.existsSync(dir)) return fileList;
  const entries = fs.readdirSync(dir, { withFileTypes: true });
  for (const entry of entries) {
    const fullPath = path.join(dir, entry.name);
    if (entry.isDirectory()) {
      findFiles(fullPath, filterRegex, fileList);
    } else if (filterRegex.test(entry.name)) {
      fileList.push(fullPath);
    }
  }
  return fileList;
}

// Helper to clean paths
function normalizePath(basePath, subPath) {
  let combined = (basePath || '') + '/' + (subPath || '');
  combined = combined.replace(/\/+/g, '/');
  if (combined.endsWith('/') && combined.length > 1) {
    combined = combined.slice(0, -1);
  }
  if (!combined.startsWith('/')) {
    combined = '/' + combined;
  }
  return combined;
}

// 1. Scan Gateway Routes
function parseGatewayYml() {
  const ymlPath = path.join(ROOT_DIR, 'api-gateway', 'src', 'main', 'resources', 'application.yml');
  if (!fs.existsSync(ymlPath)) return [];
  const content = fs.readFileSync(ymlPath, 'utf8');
  
  const routes = [];
  const lines = content.split('\n');
  let currentRoute = null;
  let inPredicates = false;
  let inFilters = false;

  for (let i = 0; i < lines.length; i++) {
    const line = lines[i];
    const trimmed = line.trim();

    if (trimmed.startsWith('- id:')) {
      if (currentRoute) routes.push(currentRoute);
      currentRoute = {
        id: trimmed.replace('- id:', '').trim(),
        uri: '',
        predicates: [],
        filters: []
      };
      inPredicates = false;
      inFilters = false;
    } else if (currentRoute) {
      if (trimmed.startsWith('uri:')) {
        currentRoute.uri = trimmed.replace('uri:', '').trim();
      } else if (trimmed.startsWith('predicates:')) {
        inPredicates = true;
        inFilters = false;
      } else if (trimmed.startsWith('filters:')) {
        inFilters = true;
        inPredicates = false;
      } else if (trimmed.startsWith('-') && inPredicates) {
        currentRoute.predicates.push(trimmed.replace(/^-\s*/, '').trim());
      } else if (trimmed.startsWith('-') && inFilters) {
        currentRoute.filters.push(trimmed.replace(/^-\s*/, '').trim());
      } else if (trimmed.startsWith('Path=')) {
        currentRoute.predicates.push(trimmed);
      } else if (/^[a-zA-Z0-9_-]+:/.test(trimmed) && !trimmed.startsWith('id:') && !trimmed.startsWith('uri:')) {
        inPredicates = false;
        inFilters = false;
      }
    }
  }
  if (currentRoute) routes.push(currentRoute);
  return routes;
}

// 2. Parse DTO definition
function findDtoClass(dtoName, serviceName) {
  const searchDirs = [
    path.join(ROOT_DIR, serviceName, 'src', 'main', 'java'),
    path.join(ROOT_DIR, 'commonlibs', 'src', 'main', 'java')
  ];
  for (const sDir of searchDirs) {
    const files = findFiles(sDir, new RegExp(`^${dtoName}\\.java$`));
    if (files.length > 0) return files[0];
  }
  return null;
}

function parseDtoFields(filePath) {
  if (!filePath || !fs.existsSync(filePath)) return null;
  const content = fs.readFileSync(filePath, 'utf8');

  // Check if enum
  const isEnum = /public\s+enum\s+\w+/.test(content);
  if (isEnum) {
    const match = content.match(/public\s+enum\s+(\w+)\s*\{([\s\S]*?)\}/);
    if (match) {
      const enumBody = match[2];
      // extract enum constants before first semicolon or closing brace
      const constants = enumBody.split(';')[0].split(',').map(c => c.trim().split('(')[0].trim()).filter(c => /^[A-Z0-9_]+$/.test(c));
      return { isEnum: true, values: constants };
    }
    return { isEnum: true, values: [] };
  }

  const fields = [];
  // Match fields and annotations
  // Simple regex parser for field definitions: (annotations...) private/protected/public Type fieldName;
  const fieldRegex = /((?:@[A-Za-z0-9_]+(?:\([^)]*\))?\s*)*)(?:private|protected|public)\s+([\w<>,\s?]+)\s+(\w+)\s*(?:=\s*[^;]+)?;/g;
  let match;
  while ((match = fieldRegex.exec(content)) !== null) {
    const rawAnnos = match[1].trim();
    const type = match[2].trim();
    const name = match[3].trim();
    if (type.includes('static') || type.includes('final') && /^[A-Z0-9_]+$/.test(name)) continue;

    const annotations = [];
    const annoRegex = /@([A-Za-z0-9_]+)(?:\(([^)]*)\))?/g;
    let aMatch;
    while ((aMatch = annoRegex.exec(rawAnnos)) !== null) {
      annotations.push({
        name: aMatch[1],
        args: aMatch[2] ? aMatch[2].trim() : ''
      });
    }

    const isRequired = annotations.some(a => ['NotNull', 'NotBlank', 'NotEmpty'].includes(a.name));
    fields.push({
      name,
      type,
      required: isRequired,
      annotations
    });
  }

  return { isEnum: false, fields };
}

// 3. Scan Controller Endpoints
function scanControllers() {
  const allEndpoints = [];
  const gatewayRoutes = parseGatewayYml();

  for (const service of SERVICES) {
    const javaDir = path.join(ROOT_DIR, service, 'src', 'main', 'java');
    const controllerFiles = findFiles(javaDir, /(?:Controller|Resource)\.java$/);

    for (const cFile of controllerFiles) {
      const content = fs.readFileSync(cFile, 'utf8');
      if (!content.includes('@RestController') && !content.includes('@Controller')) continue;

      const classNameMatch = content.match(/public\s+(?:class|interface)\s+(\w+)/);
      const className = classNameMatch ? classNameMatch[1] : path.basename(cFile, '.java');

      // Class-level RequestMapping
      let classBasePath = '';
      const classRmMatch = content.match(/@RequestMapping\s*\(\s*(?:value\s*=\s*)?\{?\s*["']([^"']+)["']/);
      if (classRmMatch) {
        classBasePath = classRmMatch[1];
      }

      // Class-level PreAuthorize
      let classPreAuth = '';
      const classPreAuthMatch = content.match(/@PreAuthorize\s*\(\s*["']([^"']+)["']\s*\)/);
      if (classPreAuthMatch) {
        classPreAuth = classPreAuthMatch[1];
      }

      // Find methods
      // Match any public method with annotations
      const methodRegex = /((?:@[A-Za-z0-9_]+(?:\((?:[^()]|\([^()]*\))*\))?\s*)+)public\s+([A-Za-z0-9_<>,\s?]+)\s+(\w+)\s*\(([\s\S]*?)\)\s*(?:throws\s+[\w,\s]+)?\s*\{/g;
      
      let mMatch;
      while ((mMatch = methodRegex.exec(content)) !== null) {
        const annotationsBlock = mMatch[1];
        const returnType = mMatch[2].trim();
        const methodName = mMatch[3].trim();
        const paramsBlock = mMatch[4].trim();

        // Detect HTTP method and subpath
        let httpMethod = 'GET';
        let subPath = '';

        const mappingMatch = annotationsBlock.match(/@(GetMapping|PostMapping|PutMapping|DeleteMapping|PatchMapping|RequestMapping)\s*(?:\(\s*(?:(?:value|path)\s*=\s*)?(?:\{?\s*["']([^"']+)["']|(?:\s*\{([^}]*)\}))?)?/);
        if (mappingMatch) {
          const mType = mappingMatch[1];
          if (mType === 'GetMapping') httpMethod = 'GET';
          else if (mType === 'PostMapping') httpMethod = 'POST';
          else if (mType === 'PutMapping') httpMethod = 'PUT';
          else if (mType === 'DeleteMapping') httpMethod = 'DELETE';
          else if (mType === 'PatchMapping') httpMethod = 'PATCH';
          else if (mType === 'RequestMapping') {
            const methodInRm = annotationsBlock.match(/method\s*=\s*(?:RequestMethod\.)?([A-Z]+)/);
            httpMethod = methodInRm ? methodInRm[1] : 'GET';
          }
          if (mappingMatch[2]) {
            subPath = mappingMatch[2];
          } else if (mappingMatch[3]) {
            const firstP = mappingMatch[3].split(',')[0].trim().replace(/["']/g, '');
            subPath = firstP;
          }
        } else {
          continue; // not a mapped endpoint
        }

        // Method-level PreAuthorize
        let methodPreAuth = classPreAuth;
        const mPreAuthMatch = annotationsBlock.match(/@PreAuthorize\s*\(\s*["']([^"']+)["']\s*\)/);
        if (mPreAuthMatch) {
          methodPreAuth = mPreAuthMatch[1];
        }

        const fullPath = normalizePath(classBasePath, subPath);

        // Parse Parameters
        const params = [];
        let requestBodyType = null;
        let isMultipart = false;
        const multipartFields = [];

        if (paramsBlock.length > 0) {
          // split params handling generics and commas
          const rawParams = [];
          let currentParam = '';
          let depth = 0;
          for (let char of paramsBlock) {
            if (char === '<' || char === '(') depth++;
            else if (char === '>' || char === ')') depth--;
            else if (char === ',' && depth === 0) {
              rawParams.push(currentParam.trim());
              currentParam = '';
              continue;
            }
            currentParam += char;
          }
          if (currentParam.trim()) rawParams.push(currentParam.trim());

          for (const rawP of rawParams) {
            const p = rawP.replace(/\s+/g, ' ');
            const isPathVariable = p.includes('@PathVariable');
            const isRequestParam = p.includes('@RequestParam');
            const isRequestBody = p.includes('@RequestBody');
            const isRequestPart = p.includes('@RequestPart');
            const isRequestHeader = p.includes('@RequestHeader');

            // param name and type
            const tokens = p.split(' ');
            const pName = tokens[tokens.length - 1];
            const pType = tokens[tokens.length - 2];

            if (isPathVariable) {
              const pvMatch = p.match(/@PathVariable(?:\s*\(\s*(?:value\s*=\s*)?["']([^"']+)["']\s*\))?/);
              const pathVarName = pvMatch && pvMatch[1] ? pvMatch[1] : pName;
              params.push({
                kind: 'path',
                name: pathVarName,
                type: pType,
                required: !p.includes('required = false')
              });
            } else if (isRequestParam) {
              const rpMatch = p.match(/@RequestParam(?:\s*\(\s*(?:(?:value|name)\s*=\s*)?["']([^"']+)["']\s*(?:,\s*required\s*=\s*(true|false))?(?:,\s*defaultValue\s*=\s*["']([^"']+)["'])?\s*\))?/);
              const queryName = rpMatch && rpMatch[1] ? rpMatch[1] : pName;
              const req = rpMatch && rpMatch[2] === 'false' ? false : !p.includes('required = false');
              const defVal = rpMatch && rpMatch[3] ? rpMatch[3] : null;
              params.push({
                kind: 'query',
                name: queryName,
                type: pType,
                required: req,
                defaultValue: defVal
              });
            } else if (isRequestHeader) {
              const rhMatch = p.match(/@RequestHeader(?:\s*\(\s*(?:(?:value|name)\s*=\s*)?["']([^"']+)["']\s*\))?/);
              const headerName = rhMatch && rhMatch[1] ? rhMatch[1] : pName;
              params.push({
                kind: 'header',
                name: headerName,
                type: pType,
                required: !p.includes('required = false')
              });
            } else if (isRequestBody) {
              requestBodyType = pType;
            } else if (isRequestPart) {
              isMultipart = true;
              const rptMatch = p.match(/@RequestPart(?:\s*\(\s*(?:(?:value|name)\s*=\s*)?["']([^"']+)["']\s*(?:,\s*required\s*=\s*(true|false))?\s*\))?/);
              const partName = rptMatch && rptMatch[1] ? rptMatch[1] : pName;
              const req = rptMatch && rptMatch[2] === 'false' ? false : true;
              multipartFields.push({
                name: partName,
                type: pType,
                required: req
              });
            }

            if (p.includes('MultipartFile')) {
              isMultipart = true;
              if (!multipartFields.some(f => f.name === pName)) {
                multipartFields.push({
                  name: pName,
                  type: pType,
                  required: !p.includes('required = false')
                });
              }
            }
          }
        }

        // Deep inspect DTO if present
        let dtoDetails = null;
        if (requestBodyType) {
          const cleanDtoType = requestBodyType.replace(/<.*>/, '').trim();
          const dtoFile = findDtoClass(cleanDtoType, service);
          if (dtoFile) {
            dtoDetails = parseDtoFields(dtoFile);
            if (dtoDetails && dtoDetails.fields) {
              // check any nested types
              for (const f of dtoDetails.fields) {
                const subDtoFile = findDtoClass(f.type.replace(/<.*>/, '').trim(), service);
                if (subDtoFile) {
                  f.nested = parseDtoFields(subDtoFile);
                }
              }
            }
          }
        }

        // Determine matching gateway route
        let matchedGatewayRoute = null;
        for (const gr of gatewayRoutes) {
          // Check predicates
          const hasPath = gr.predicates.some(pred => {
            const pathMatch = pred.match(/Path=([^,]+)/) || pred.match(/\/api\/[^\s,]+/);
            if (!pathMatch) return false;
            const routePattern = (pathMatch[1] || pathMatch[0]).trim();
            // check if routePattern matches fullPath
            const prefix = routePattern.replace(/\/\*\*.*$/, '').replace(/\{[^}]+\}/g, '[^/]+');
            const regex = new RegExp('^' + prefix);
            return regex.test(fullPath);
          });
          if (hasPath) {
            matchedGatewayRoute = gr;
            break;
          }
        }

        allEndpoints.push({
          service,
          controller: className,
          methodName,
          httpMethod,
          servicePath: fullPath,
          gatewayPath: fullPath, // standard is forwarded 1:1
          gatewayRouteId: matchedGatewayRoute ? matchedGatewayRoute.id : null,
          preAuthorize: methodPreAuth,
          returnType,
          isMultipart,
          multipartFields,
          requestBodyType,
          dtoDetails,
          params
        });
      }
    }
  }

  return allEndpoints;
}

const endpoints = scanControllers();
console.log(`Successfully audited ${endpoints.length} controller endpoints across all microservices.`);

// Summary by service
const byService = {};
endpoints.forEach(e => {
  byService[e.service] = (byService[e.service] || 0) + 1;
});
console.log('\nEndpoints per service:');
console.table(byService);

// Save output
const outDir = path.join(ROOT_DIR, 'docs', 'api-audit');
if (!fs.existsSync(outDir)) {
  fs.mkdirSync(outDir, { recursive: true });
}
fs.writeFileSync(path.join(outDir, 'api_inventory.json'), JSON.stringify(endpoints, null, 2), 'utf8');
console.log(`\nAudit inventory saved to ${path.join(outDir, 'api_inventory.json')}`);
