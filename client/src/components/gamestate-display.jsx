import Accordion from 'react-bootstrap/Accordion';

import getRoleName from '../helpers/role-name';

export default function GamestateDisplay({ data, players }) {
    function renderAccordion(data, players) {
        const res = [];
        data.forEach((val) => {
            const roles = [];
            val.roles.forEach((role) => {
                roles.push(<div>{`${getRoleName(role.role)}: ${role.percentage.toFixed(1)}% (${role.count}/${role.total})`}</div>);
            });

            res.push(
            <Accordion.Item eventKey={val.player}>
                <Accordion.Header>{players[val.player]}</Accordion.Header>
                <Accordion.Body>{roles}</Accordion.Body>
            </Accordion.Item>
            );
        });
        return res;
    }
    
    return(
        <>
        <Accordion>
            {renderAccordion(data, players)}
        </Accordion>
        </>
    )
}